package cameron_winter.getting_killed.service;

import cameron_winter.getting_killed.dto.QueryIntent;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class IntentParserService {

	private static final Pattern JSON_BLOCK = Pattern.compile("\\{.*\\}", Pattern.DOTALL);

	private final RestClient llmRestClient;
	private final ObjectMapper objectMapper;
	private final String apiKey;
	private final String model;

	public IntentParserService(
			RestClient llmRestClient,
			ObjectMapper objectMapper,
			@Value("${llm.api-key:}") String apiKey,
			@Value("${llm.model:openai/gpt-4o-mini}") String model) {
		this.llmRestClient = llmRestClient;
		this.objectMapper = objectMapper;
		this.apiKey = apiKey;
		this.model = model;
	}

	public QueryIntent parse(String question) {
		if (apiKey == null || apiKey.isBlank()) {
			return parseWithRules(question);
		}
		return parseWithLlm(question);
	}

	private QueryIntent parseWithLlm(String question) {
		String systemPrompt = """
				You convert natural language questions about sales data into JSON query intent.
				Available fields: category, region, amount, saleDate.
				Categories: Electronics, Clothing, Food.
				Regions: North, South, East, West.
				Return ONLY valid JSON with keys:
				queryType (LIST|SUM|COUNT|TOP),
				groupBy (category|region|null),
				filterField (category|region|null),
				filterValue (string|null),
				limit (integer|null),
				visualization (table|bar|pie).
				""";

		Map<String, Object> requestBody = Map.of(
				"model", model,
				"messages", List.of(
						Map.of("role", "system", "content", systemPrompt),
						Map.of("role", "user", "content", question)),
				"temperature", 0);

		String response = llmRestClient.post()
				.uri("/chat/completions")
				.header("Authorization", "Bearer " + apiKey)
				.contentType(MediaType.APPLICATION_JSON)
				.body(requestBody)
				.retrieve()
				.body(String.class);

		try {
			JsonNode root = objectMapper.readTree(response);
			String content = root.path("choices").path(0).path("message").path("content").asText();
			Matcher matcher = JSON_BLOCK.matcher(content);
			if (matcher.find()) {
				return objectMapper.readValue(matcher.group(), QueryIntent.class);
			}
		} catch (Exception ignored) {
			// fall through to rules
		}
		return parseWithRules(question);
	}

	QueryIntent parseWithRules(String question) {
		String q = question.toLowerCase(Locale.ROOT);

		String filterField = null;
		String filterValue = null;
		if (q.contains("electronics")) {
			filterField = "category";
			filterValue = "Electronics";
		} else if (q.contains("clothing")) {
			filterField = "category";
			filterValue = "Clothing";
		} else if (q.contains("food")) {
			filterField = "category";
			filterValue = "Food";
		} else if (q.contains("north")) {
			filterField = "region";
			filterValue = "North";
		} else if (q.contains("south")) {
			filterField = "region";
			filterValue = "South";
		} else if (q.contains("east")) {
			filterField = "region";
			filterValue = "East";
		} else if (q.contains("west")) {
			filterField = "region";
			filterValue = "West";
		}

		if (q.contains("top") || q.contains("highest") || q.contains("largest")) {
			return new QueryIntent(QueryIntent.TOP, null, filterField, filterValue, 5, "table");
		}
		if (q.contains("count") || q.contains("how many")) {
			String groupBy = q.contains("region") ? "region" : "category";
			return new QueryIntent(QueryIntent.COUNT, groupBy, filterField, filterValue, null, "bar");
		}
		if (q.contains("total") || q.contains("sum") || q.contains("revenue") || q.contains("sales by")) {
			String groupBy = q.contains("region") ? "region" : "category";
			return new QueryIntent(QueryIntent.SUM, groupBy, filterField, filterValue, null, "bar");
		}

		return new QueryIntent(QueryIntent.LIST, null, filterField, filterValue, 20, "table");
	}
}

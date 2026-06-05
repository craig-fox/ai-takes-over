package cameron_winter.getting_killed.dto;

import java.util.List;
import java.util.Map;

public record QueryResponse(
		String question,
		QueryIntent intent,
		List<String> columns,
		List<Map<String, Object>> rows,
		String visualization,
		String summary) {
}

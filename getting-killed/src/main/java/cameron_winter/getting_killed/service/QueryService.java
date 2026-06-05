package cameron_winter.getting_killed.service;

import cameron_winter.getting_killed.dto.QueryIntent;
import cameron_winter.getting_killed.dto.QueryResponse;
import org.springframework.stereotype.Service;

@Service
public class QueryService {

	private final IntentParserService intentParserService;
	private final QueryExecutorService queryExecutorService;

	public QueryService(IntentParserService intentParserService, QueryExecutorService queryExecutorService) {
		this.intentParserService = intentParserService;
		this.queryExecutorService = queryExecutorService;
	}

	public QueryResponse ask(String question) {
		QueryIntent intent = intentParserService.parse(question);
		return queryExecutorService.execute(question, intent);
	}
}

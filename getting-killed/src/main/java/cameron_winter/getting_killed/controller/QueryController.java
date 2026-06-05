package cameron_winter.getting_killed.controller;

import cameron_winter.getting_killed.dto.QueryRequest;
import cameron_winter.getting_killed.dto.QueryResponse;
import cameron_winter.getting_killed.service.QueryService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class QueryController {

	private final QueryService queryService;

	public QueryController(QueryService queryService) {
		this.queryService = queryService;
	}

	@PostMapping("/query")
	public QueryResponse query(@RequestBody QueryRequest request) {
		return queryService.ask(request.question());
	}
}

package cameron_winter.getting_killed.service;

import cameron_winter.getting_killed.dto.QueryIntent;
import cameron_winter.getting_killed.dto.QueryResponse;
import cameron_winter.getting_killed.entity.Sale;
import cameron_winter.getting_killed.repository.SaleRepository;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class QueryExecutorService {

	private final SaleRepository saleRepository;

	public QueryExecutorService(SaleRepository saleRepository) {
		this.saleRepository = saleRepository;
	}

	public QueryResponse execute(String question, QueryIntent intent) {
		return switch (intent.queryType()) {
			case QueryIntent.SUM -> executeSum(question, intent);
			case QueryIntent.COUNT -> executeCount(question, intent);
			case QueryIntent.TOP -> executeTop(question, intent);
			default -> executeList(question, intent);
		};
	}

	private QueryResponse executeSum(String question, QueryIntent intent) {
		List<Object[]> raw = "region".equalsIgnoreCase(intent.groupBy())
				? saleRepository.sumAmountByRegion()
				: saleRepository.sumAmountByCategory();

		List<String> columns = List.of(label(intent.groupBy()), "totalAmount");
		List<Map<String, Object>> rows = new ArrayList<>();
		for (Object[] row : raw) {
			rows.add(Map.of(
					label(intent.groupBy()), row[0],
					"totalAmount", row[1]));
		}

		return new QueryResponse(
				question,
				intent,
				columns,
				rows,
				intent.visualization() != null ? intent.visualization() : "bar",
				"Aggregated sales totals by " + intent.groupBy());
	}

	private QueryResponse executeCount(String question, QueryIntent intent) {
		List<Object[]> raw = saleRepository.countByCategory();
		List<String> columns = List.of("category", "count");
		List<Map<String, Object>> rows = new ArrayList<>();
		for (Object[] row : raw) {
			rows.add(Map.of("category", row[0], "count", row[1]));
		}

		return new QueryResponse(
				question,
				intent,
				columns,
				rows,
				intent.visualization() != null ? intent.visualization() : "bar",
				"Sale counts by category");
	}

	private QueryResponse executeTop(String question, QueryIntent intent) {
		List<Sale> sales = saleRepository.findTopByAmount();
		int limit = intent.limit() != null ? intent.limit() : 5;
		List<Sale> filtered = applyFilter(sales, intent).stream().limit(limit).toList();

		List<String> columns = List.of("category", "region", "amount", "saleDate");
		List<Map<String, Object>> rows = filtered.stream()
				.map(this::toRow)
				.toList();

		return new QueryResponse(
				question,
				intent,
				columns,
				rows,
				"table",
				"Top " + limit + " sales by amount");
	}

	private QueryResponse executeList(String question, QueryIntent intent) {
		List<Sale> sales = saleRepository.findAll();
		List<Sale> filtered = applyFilter(sales, intent);
		int limit = intent.limit() != null ? intent.limit() : 20;
		List<Sale> limited = filtered.stream().limit(limit).toList();

		List<String> columns = List.of("category", "region", "amount", "saleDate");
		List<Map<String, Object>> rows = limited.stream()
				.map(this::toRow)
				.toList();

		return new QueryResponse(
				question,
				intent,
				columns,
				rows,
				intent.visualization() != null ? intent.visualization() : "table",
				"Listing up to " + limit + " sales records");
	}

	private List<Sale> applyFilter(List<Sale> sales, QueryIntent intent) {
		if (intent.filterField() == null || intent.filterValue() == null) {
			return sales;
		}
		return sales.stream()
				.filter(sale -> matchesFilter(sale, intent))
				.toList();
	}

	private boolean matchesFilter(Sale sale, QueryIntent intent) {
		return switch (intent.filterField()) {
			case "category" -> sale.getCategory().equalsIgnoreCase(intent.filterValue());
			case "region" -> sale.getRegion().equalsIgnoreCase(intent.filterValue());
			default -> true;
		};
	}

	private Map<String, Object> toRow(Sale sale) {
		Map<String, Object> row = new LinkedHashMap<>();
		row.put("category", sale.getCategory());
		row.put("region", sale.getRegion());
		row.put("amount", sale.getAmount());
		row.put("saleDate", sale.getSaleDate());
		return row;
	}

	private String label(String groupBy) {
		return groupBy != null ? groupBy : "category";
	}
}

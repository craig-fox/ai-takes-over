package cameron_winter.getting_killed.dto;

public record QueryIntent(
		String queryType,
		String groupBy,
		String filterField,
		String filterValue,
		Integer limit,
		String visualization) {

	public static final String LIST = "LIST";
	public static final String SUM = "SUM";
	public static final String COUNT = "COUNT";
	public static final String TOP = "TOP";
}

package cameron_winter.getting_killed.repository;

import cameron_winter.getting_killed.entity.Sale;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface SaleRepository extends JpaRepository<Sale, Long> {

	List<Sale> findByCategoryIgnoreCase(String category);

	List<Sale> findByRegionIgnoreCase(String region);

	@Query("SELECT s.category, SUM(s.amount) FROM Sale s GROUP BY s.category ORDER BY SUM(s.amount) DESC")
	List<Object[]> sumAmountByCategory();

	@Query("SELECT s.region, SUM(s.amount) FROM Sale s GROUP BY s.region ORDER BY SUM(s.amount) DESC")
	List<Object[]> sumAmountByRegion();

	@Query("SELECT s.category, COUNT(s) FROM Sale s GROUP BY s.category ORDER BY COUNT(s) DESC")
	List<Object[]> countByCategory();

	@Query("SELECT s FROM Sale s ORDER BY s.amount DESC")
	List<Sale> findTopByAmount();
}

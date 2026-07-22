package com.pratik.agriinventory.inventory.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.pratik.agriinventory.inventory.entity.Inventory;

@Repository
public interface InventoryRepository extends JpaRepository<Inventory, Long> {

	List<Inventory> findByProductId(Long productId);

	List<Inventory> findByUserId(Long userId);

	long countByCreatedAtBetween(LocalDateTime start, LocalDateTime end);

	Page<Inventory> findByCityContainingIgnoreCase(String city, Pageable pageable);

	Page<Inventory> findByProductId(Long productId, Pageable pageable);

	Page<Inventory> findByUserId(Long userId, Pageable pageable);

	Page<Inventory> findByCityContainingIgnoreCaseAndProductId(String city, Long productId, Pageable pageable);

	@Query("""
			SELECT i.product.name, COUNT(i)
			FROM Inventory i
			GROUP BY i.product.name
			ORDER BY COUNT(i) DESC
			""")
	List<Object[]> getProductSummary();

	@Query("""
			SELECT i.city, COUNT(i)
			FROM Inventory i
			GROUP BY i.city
			ORDER BY COUNT(i) DESC
			""")
	List<Object[]> getCitySummary();

	List<Inventory> findTop10ByOrderByCreatedAtDesc();
}
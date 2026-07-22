package com.pratik.agriinventory.product.repository;

import com.pratik.agriinventory.product.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {
    Optional<Product> findByNameIgnoreCase(String name);
    List<Product> findByActiveTrue();
    boolean existsByNameIgnoreCase(String name);
}

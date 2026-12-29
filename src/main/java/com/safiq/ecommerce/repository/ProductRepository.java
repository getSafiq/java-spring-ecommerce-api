package com.safiq.ecommerce.repository;

import com.safiq.ecommerce.domain.Product;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductRepository extends JpaRepository<Product, UUID> {
  Optional<Product> findBySku(String sku);

  boolean existsBySku(String sku);

  @Query(
      """
      SELECT p FROM Product p
      WHERE p.active = true
        AND (:category IS NULL OR LOWER(p.category) = LOWER(:category))
        AND (:query IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :query, '%'))
             OR LOWER(p.description) LIKE LOWER(CONCAT('%', :query, '%')))
      """)
  Page<Product> searchActive(
      @Param("category") String category, @Param("query") String query, Pageable pageable);
}

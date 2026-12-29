package com.safiq.ecommerce.repository;

import com.safiq.ecommerce.domain.Order;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, UUID> {
  Page<Order> findByUserIdOrderByCreatedAtDesc(UUID userId, Pageable pageable);
}

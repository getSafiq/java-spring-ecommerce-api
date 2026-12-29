package com.safiq.ecommerce.repository;

import com.safiq.ecommerce.domain.Cart;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CartRepository extends JpaRepository<Cart, UUID> {
  Optional<Cart> findByUserId(UUID userId);
}

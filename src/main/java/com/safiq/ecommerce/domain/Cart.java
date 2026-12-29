package com.safiq.ecommerce.domain;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "carts")
public class Cart {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @OneToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "user_id", nullable = false, unique = true)
  private User user;

  @OneToMany(mappedBy = "cart", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<CartItem> items = new ArrayList<>();

  @Column(nullable = false)
  private Instant updatedAt = Instant.now();

  protected Cart() {}

  public Cart(User user) {
    this.user = user;
  }

  public void addOrUpdateItem(Product product, int quantity) {
    items.stream()
        .filter(i -> i.getProduct().getId().equals(product.getId()))
        .findFirst()
        .ifPresentOrElse(
            existing -> existing.setQuantity(existing.getQuantity() + quantity),
            () -> items.add(new CartItem(this, product, quantity)));
    this.updatedAt = Instant.now();
  }

  public void setItemQuantity(UUID productId, int quantity) {
    items.stream()
        .filter(i -> i.getProduct().getId().equals(productId))
        .findFirst()
        .ifPresent(existing -> existing.setQuantity(quantity));
    this.updatedAt = Instant.now();
  }

  public void removeItem(UUID productId) {
    items.removeIf(i -> i.getProduct().getId().equals(productId));
    this.updatedAt = Instant.now();
  }

  public void clear() {
    items.clear();
    this.updatedAt = Instant.now();
  }

  public BigDecimal calculateTotal() {
    return items.stream().map(CartItem::lineTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
  }

  public UUID getId() {
    return id;
  }

  public User getUser() {
    return user;
  }

  public List<CartItem> getItems() {
    return items;
  }

  public Instant getUpdatedAt() {
    return updatedAt;
  }
}

package com.safiq.ecommerce.web.dto;

import com.safiq.ecommerce.domain.Cart;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class CartDtos {
  private CartDtos() {}

  public record AddCartItemRequest(@NotNull UUID productId, @Min(1) int quantity) {}

  public record UpdateCartItemRequest(@Min(1) int quantity) {}

  public record CartItemResponse(
      UUID productId,
      String sku,
      String productName,
      BigDecimal unitPrice,
      int quantity,
      BigDecimal lineTotal) {}

  public record CartResponse(
      UUID cartId, List<CartItemResponse> items, BigDecimal totalAmount, Instant updatedAt) {
    public static CartResponse from(Cart cart) {
      List<CartItemResponse> items =
          cart.getItems().stream()
              .map(
                  i ->
                      new CartItemResponse(
                          i.getProduct().getId(),
                          i.getProduct().getSku(),
                          i.getProduct().getName(),
                          i.getProduct().getPrice(),
                          i.getQuantity(),
                          i.lineTotal()))
              .toList();
      return new CartResponse(cart.getId(), items, cart.calculateTotal(), cart.getUpdatedAt());
    }
  }
}

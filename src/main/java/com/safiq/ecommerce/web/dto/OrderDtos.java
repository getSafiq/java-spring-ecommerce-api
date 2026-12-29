package com.safiq.ecommerce.web.dto;

import com.safiq.ecommerce.domain.Order;
import com.safiq.ecommerce.domain.OrderStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class OrderDtos {
  private OrderDtos() {}

  public record CheckoutRequest(@NotBlank @Size(max = 300) String shippingAddress) {}

  public record UpdateOrderStatusRequest(@NotNull OrderStatus status) {}

  public record OrderItemResponse(
      UUID productId,
      String sku,
      String productName,
      int quantity,
      BigDecimal unitPrice,
      BigDecimal lineTotal) {}

  public record OrderResponse(
      UUID id,
      OrderStatus status,
      BigDecimal totalAmount,
      String shippingAddress,
      List<OrderItemResponse> items,
      Instant createdAt) {
    public static OrderResponse from(Order order) {
      List<OrderItemResponse> items =
          order.getItems().stream()
              .map(
                  i ->
                      new OrderItemResponse(
                          i.getProduct().getId(),
                          i.getProduct().getSku(),
                          i.getProduct().getName(),
                          i.getQuantity(),
                          i.getUnitPrice(),
                          i.lineTotal()))
              .toList();
      return new OrderResponse(
          order.getId(),
          order.getStatus(),
          order.getTotalAmount(),
          order.getShippingAddress(),
          items,
          order.getCreatedAt());
    }
  }
}

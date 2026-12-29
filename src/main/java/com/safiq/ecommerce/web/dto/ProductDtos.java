package com.safiq.ecommerce.web.dto;

import com.safiq.ecommerce.domain.Product;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public final class ProductDtos {
  private ProductDtos() {}

  public record CreateProductRequest(
      @NotBlank @Size(max = 64) String sku,
      @NotBlank @Size(max = 200) String name,
      @Size(max = 2000) String description,
      @NotBlank @Size(max = 80) String category,
      @NotNull @DecimalMin("0.01") BigDecimal price,
      @Min(0) int stockQuantity) {}

  public record UpdateProductRequest(
      @NotBlank @Size(max = 200) String name,
      @Size(max = 2000) String description,
      @NotBlank @Size(max = 80) String category,
      @NotNull @DecimalMin("0.01") BigDecimal price,
      @Min(0) int stockQuantity,
      boolean active) {}

  public record ProductResponse(
      UUID id,
      String sku,
      String name,
      String description,
      String category,
      BigDecimal price,
      int stockQuantity,
      boolean active,
      Instant createdAt) {
    public static ProductResponse from(Product p) {
      return new ProductResponse(
          p.getId(),
          p.getSku(),
          p.getName(),
          p.getDescription(),
          p.getCategory(),
          p.getPrice(),
          p.getStockQuantity(),
          p.isActive(),
          p.getCreatedAt());
    }
  }
}

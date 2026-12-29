package com.safiq.ecommerce;

import static org.assertj.core.api.Assertions.assertThat;

import com.safiq.ecommerce.domain.Product;
import com.safiq.ecommerce.repository.ProductRepository;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest
@Testcontainers(disabledWithoutDocker = true)
class PostgresTestcontainersIntegrationTest {

  @Container @ServiceConnection
  static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

  @Autowired private ProductRepository productRepository;

  @Test
  void persistsAndQueriesProductInRealPostgres() {
    Product saved =
        productRepository.save(
            new Product(
                "TC-KB-01",
                "Mechanical Keyboard",
                "Hot-swappable tactile keyboard",
                "Peripherals",
                new BigDecimal("129.50"),
                25));

    assertThat(productRepository.findBySku("TC-KB-01"))
        .isPresent()
        .get()
        .extracting(Product::getId)
        .isEqualTo(saved.getId());
  }
}

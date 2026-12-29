package com.safiq.ecommerce.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class EcommerceApiIntegrationTest {

  @Autowired private MockMvc mockMvc;
  @Autowired private ObjectMapper objectMapper;

  @Test
  void fullEcommerceLifecycle_registerCatalogCartCheckoutAndCancel() throws Exception {
    // 1. Register ADMIN and CUSTOMER
    String adminToken = registerAndGetToken("admin@shop.test", "Admin User", "ADMIN");
    String customerToken = registerAndGetToken("buyer@shop.test", "Buyer User", "CUSTOMER");

    // 2. Customer cannot create product
    String productJson =
        """
        {
          "sku": "LAPTOP-PRO-15",
          "name": "Pro Laptop 15",
          "description": "15-inch workstation laptop",
          "category": "Electronics",
          "price": 1499.99,
          "stockQuantity": 5
        }
        """;
    mockMvc
        .perform(
            post("/api/v1/products")
                .header("Authorization", "Bearer " + customerToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(productJson))
        .andExpect(status().isForbidden());

    // 3. Admin creates product
    MvcResult createRes =
        mockMvc
            .perform(
                post("/api/v1/products")
                    .header("Authorization", "Bearer " + adminToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(productJson))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.sku").value("LAPTOP-PRO-15"))
            .andReturn();
    String productId =
        objectMapper.readTree(createRes.getResponse().getContentAsString()).get("id").asText();

    // 4. Public search finds product
    mockMvc
        .perform(get("/api/v1/products").param("category", "Electronics").param("q", "Laptop"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content[0].id").value(productId));

    // 5. Customer adds 2 units to cart
    mockMvc
        .perform(
            post("/api/v1/cart/items")
                .header("Authorization", "Bearer " + customerToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"productId\": \"" + productId + "\", \"quantity\": 2}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.totalAmount").value(2999.98));

    // 6. Customer checks out order -> stock becomes 3
    MvcResult orderRes =
        mockMvc
            .perform(
                post("/api/v1/orders/checkout")
                    .header("Authorization", "Bearer " + customerToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"shippingAddress\": \"123 Gulshan Ave, Dhaka\"}"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.status").value("PENDING"))
            .andExpect(jsonPath("$.totalAmount").value(2999.98))
            .andReturn();
    String orderId =
        objectMapper.readTree(orderRes.getResponse().getContentAsString()).get("id").asText();

    mockMvc
        .perform(get("/api/v1/products/" + productId))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.stockQuantity").value(3));

    // 7. Customer cancels order -> stock restored to 5
    mockMvc
        .perform(
            post("/api/v1/orders/" + orderId + "/cancel")
                .header("Authorization", "Bearer " + customerToken))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("CANCELLED"));

    mockMvc
        .perform(get("/api/v1/products/" + productId))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.stockQuantity").value(5));

    // 8. Admin can update order status
    mockMvc
        .perform(
            patch("/api/v1/orders/" + orderId + "/status")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\": \"CONFIRMED\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("CONFIRMED"));
  }

  @Test
  void rejectsInsufficientStockOnCartAdd() throws Exception {
    String adminToken = registerAndGetToken("admin2@shop.test", "Admin Two", "ADMIN");
    String customerToken = registerAndGetToken("buyer2@shop.test", "Buyer Two", "CUSTOMER");

    MvcResult createRes =
        mockMvc
            .perform(
                post("/api/v1/products")
                    .header("Authorization", "Bearer " + adminToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(
                        """
                        {
                          "sku": "HEADSET-01",
                          "name": "Studio Headset",
                          "description": "Noise-cancelling headset",
                          "category": "Audio",
                          "price": 199.00,
                          "stockQuantity": 1
                        }
                        """))
            .andExpect(status().isCreated())
            .andReturn();
    String productId =
        objectMapper.readTree(createRes.getResponse().getContentAsString()).get("id").asText();

    mockMvc
        .perform(
            post("/api/v1/cart/items")
                .header("Authorization", "Bearer " + customerToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"productId\": \"" + productId + "\", \"quantity\": 3}"))
        .andExpect(status().isConflict());
  }

  private String registerAndGetToken(String email, String fullName, String role) throws Exception {
    MvcResult res =
        mockMvc
            .perform(
                post("/api/v1/auth/register")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(
                        String.format(
                            "{\"email\":\"%s\",\"fullName\":\"%s\",\"password\":\"StrongPass123!\",\"role\":\"%s\"}",
                            email, fullName, role)))
            .andExpect(status().isCreated())
            .andReturn();
    JsonNode node = objectMapper.readTree(res.getResponse().getContentAsString());
    assertThat(node.get("accessToken").asText()).isNotBlank();
    return node.get("accessToken").asText();
  }
}

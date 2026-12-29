package com.safiq.ecommerce.web;

import com.safiq.ecommerce.service.OrderService;
import com.safiq.ecommerce.web.dto.OrderDtos.CheckoutRequest;
import com.safiq.ecommerce.web.dto.OrderDtos.OrderResponse;
import com.safiq.ecommerce.web.dto.OrderDtos.UpdateOrderStatusRequest;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

  private final OrderService orderService;

  public OrderController(OrderService orderService) {
    this.orderService = orderService;
  }

  @PostMapping("/checkout")
  @ResponseStatus(HttpStatus.CREATED)
  public OrderResponse checkout(Authentication auth, @Valid @RequestBody CheckoutRequest request) {
    return orderService.checkout(auth.getName(), request);
  }

  @GetMapping
  public Page<OrderResponse> listMyOrders(
      Authentication auth, @PageableDefault(size = 20) Pageable pageable) {
    return orderService.listMyOrders(auth.getName(), pageable);
  }

  @GetMapping("/{id}")
  public OrderResponse getOrder(Authentication auth, @PathVariable UUID id) {
    return orderService.getOrder(id, auth.getName(), isAdmin(auth));
  }

  @PostMapping("/{id}/cancel")
  public OrderResponse cancelOrder(Authentication auth, @PathVariable UUID id) {
    return orderService.cancelOrder(id, auth.getName(), isAdmin(auth));
  }

  @PatchMapping("/{id}/status")
  @PreAuthorize("hasRole('ADMIN')")
  public OrderResponse updateStatus(
      @PathVariable UUID id, @Valid @RequestBody UpdateOrderStatusRequest request) {
    return orderService.updateStatus(id, request.status());
  }

  private boolean isAdmin(Authentication auth) {
    return auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
  }
}

package com.safiq.ecommerce.web;

import com.safiq.ecommerce.service.CartService;
import com.safiq.ecommerce.web.dto.CartDtos.AddCartItemRequest;
import com.safiq.ecommerce.web.dto.CartDtos.CartResponse;
import com.safiq.ecommerce.web.dto.CartDtos.UpdateCartItemRequest;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/cart")
public class CartController {

  private final CartService cartService;

  public CartController(CartService cartService) {
    this.cartService = cartService;
  }

  @GetMapping
  public CartResponse getCart(Authentication auth) {
    return cartService.getCart(auth.getName());
  }

  @PostMapping("/items")
  public CartResponse addItem(Authentication auth, @Valid @RequestBody AddCartItemRequest request) {
    return cartService.addItem(auth.getName(), request);
  }

  @PutMapping("/items/{productId}")
  public CartResponse updateItem(
      Authentication auth,
      @PathVariable UUID productId,
      @Valid @RequestBody UpdateCartItemRequest request) {
    return cartService.updateItemQuantity(auth.getName(), productId, request.quantity());
  }

  @DeleteMapping("/items/{productId}")
  public CartResponse removeItem(Authentication auth, @PathVariable UUID productId) {
    return cartService.removeItem(auth.getName(), productId);
  }

  @DeleteMapping
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void clearCart(Authentication auth) {
    cartService.clearCart(auth.getName());
  }
}

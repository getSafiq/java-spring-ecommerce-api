package com.safiq.ecommerce.service;

import com.safiq.ecommerce.domain.Cart;
import com.safiq.ecommerce.domain.Product;
import com.safiq.ecommerce.domain.User;
import com.safiq.ecommerce.repository.CartRepository;
import com.safiq.ecommerce.repository.ProductRepository;
import com.safiq.ecommerce.repository.UserRepository;
import com.safiq.ecommerce.web.dto.CartDtos.AddCartItemRequest;
import com.safiq.ecommerce.web.dto.CartDtos.CartResponse;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CartService {

  private final CartRepository cartRepository;
  private final ProductRepository productRepository;
  private final UserRepository userRepository;

  public CartService(
      CartRepository cartRepository,
      ProductRepository productRepository,
      UserRepository userRepository) {
    this.cartRepository = cartRepository;
    this.productRepository = productRepository;
    this.userRepository = userRepository;
  }

  @Transactional
  public CartResponse getCart(String userEmail) {
    Cart cart = getOrCreateCart(userEmail);
    return CartResponse.from(cart);
  }

  @Transactional
  public CartResponse addItem(String userEmail, AddCartItemRequest req) {
    Cart cart = getOrCreateCart(userEmail);
    Product product =
        productRepository
            .findById(req.productId())
            .filter(Product::isActive)
            .orElseThrow(
                () ->
                    new ResourceNotFoundException("Active product not found: " + req.productId()));

    int existingQty =
        cart.getItems().stream()
            .filter(i -> i.getProduct().getId().equals(product.getId()))
            .mapToInt(i -> i.getQuantity())
            .sum();
    if (product.getStockQuantity() < existingQty + req.quantity()) {
      throw new BusinessRuleException(
          "Insufficient stock for SKU "
              + product.getSku()
              + " (available="
              + product.getStockQuantity()
              + ")");
    }
    cart.addOrUpdateItem(product, req.quantity());
    return CartResponse.from(cartRepository.save(cart));
  }

  @Transactional
  public CartResponse updateItemQuantity(String userEmail, UUID productId, int quantity) {
    Cart cart = getOrCreateCart(userEmail);
    Product product =
        productRepository
            .findById(productId)
            .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + productId));
    if (product.getStockQuantity() < quantity) {
      throw new BusinessRuleException("Insufficient stock for SKU " + product.getSku());
    }
    cart.setItemQuantity(productId, quantity);
    return CartResponse.from(cartRepository.save(cart));
  }

  @Transactional
  public CartResponse removeItem(String userEmail, UUID productId) {
    Cart cart = getOrCreateCart(userEmail);
    cart.removeItem(productId);
    return CartResponse.from(cartRepository.save(cart));
  }

  @Transactional
  public void clearCart(String userEmail) {
    Cart cart = getOrCreateCart(userEmail);
    cart.clear();
    cartRepository.save(cart);
  }

  Cart getOrCreateCart(String userEmail) {
    User user =
        userRepository
            .findByEmail(userEmail.toLowerCase())
            .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userEmail));
    return cartRepository
        .findByUserId(user.getId())
        .orElseGet(() -> cartRepository.save(new Cart(user)));
  }
}

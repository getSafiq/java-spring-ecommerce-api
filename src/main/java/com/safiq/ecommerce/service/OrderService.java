package com.safiq.ecommerce.service;

import com.safiq.ecommerce.domain.Cart;
import com.safiq.ecommerce.domain.CartItem;
import com.safiq.ecommerce.domain.Order;
import com.safiq.ecommerce.domain.OrderItem;
import com.safiq.ecommerce.domain.OrderStatus;
import com.safiq.ecommerce.domain.Product;
import com.safiq.ecommerce.domain.User;
import com.safiq.ecommerce.repository.CartRepository;
import com.safiq.ecommerce.repository.OrderRepository;
import com.safiq.ecommerce.repository.ProductRepository;
import com.safiq.ecommerce.repository.UserRepository;
import com.safiq.ecommerce.web.dto.OrderDtos.CheckoutRequest;
import com.safiq.ecommerce.web.dto.OrderDtos.OrderResponse;
import java.math.BigDecimal;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

  private static final Logger log = LoggerFactory.getLogger(OrderService.class);

  private final OrderRepository orderRepository;
  private final CartRepository cartRepository;
  private final ProductRepository productRepository;
  private final UserRepository userRepository;

  public OrderService(
      OrderRepository orderRepository,
      CartRepository cartRepository,
      ProductRepository productRepository,
      UserRepository userRepository) {
    this.orderRepository = orderRepository;
    this.cartRepository = cartRepository;
    this.productRepository = productRepository;
    this.userRepository = userRepository;
  }

  @Transactional
  public OrderResponse checkout(String userEmail, CheckoutRequest req) {
    User user =
        userRepository
            .findByEmail(userEmail.toLowerCase())
            .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userEmail));
    Cart cart =
        cartRepository
            .findByUserId(user.getId())
            .orElseThrow(() -> new BusinessRuleException("Cart is empty"));

    if (cart.getItems().isEmpty()) {
      throw new BusinessRuleException("Cannot checkout an empty cart");
    }

    BigDecimal total = BigDecimal.ZERO;
    for (CartItem item : cart.getItems()) {
      Product product = item.getProduct();
      if (!product.isActive()) {
        throw new BusinessRuleException("Product is no longer available: " + product.getSku());
      }
      if (product.getStockQuantity() < item.getQuantity()) {
        throw new BusinessRuleException("Insufficient stock for product: " + product.getSku());
      }
      total = total.add(item.lineTotal());
    }

    Order order = new Order(user, req.shippingAddress(), total);
    for (CartItem item : cart.getItems()) {
      Product product = item.getProduct();
      product.decrementStock(item.getQuantity());
      productRepository.save(product);
      order.addItem(product, item.getQuantity());
    }

    Order saved = orderRepository.save(order);
    cart.clear();
    cartRepository.save(cart);

    log.info(
        "Created order id={} userId={} total={} items={}",
        saved.getId(),
        user.getId(),
        saved.getTotalAmount(),
        saved.getItems().size());
    return OrderResponse.from(saved);
  }

  @Transactional(readOnly = true)
  public Page<OrderResponse> listMyOrders(String userEmail, Pageable pageable) {
    User user =
        userRepository
            .findByEmail(userEmail.toLowerCase())
            .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userEmail));
    return orderRepository
        .findByUserIdOrderByCreatedAtDesc(user.getId(), pageable)
        .map(OrderResponse::from);
  }

  @Transactional(readOnly = true)
  public OrderResponse getOrder(UUID orderId, String userEmail, boolean isAdmin) {
    Order order =
        orderRepository
            .findById(orderId)
            .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));
    if (!isAdmin && !order.getUser().getEmail().equalsIgnoreCase(userEmail)) {
      throw new ResourceNotFoundException("Order not found: " + orderId);
    }
    return OrderResponse.from(order);
  }

  @Transactional
  public OrderResponse cancelOrder(UUID orderId, String userEmail, boolean isAdmin) {
    Order order =
        orderRepository
            .findById(orderId)
            .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));
    if (!isAdmin && !order.getUser().getEmail().equalsIgnoreCase(userEmail)) {
      throw new ResourceNotFoundException("Order not found: " + orderId);
    }
    if (order.getStatus() == OrderStatus.SHIPPED || order.getStatus() == OrderStatus.DELIVERED) {
      throw new BusinessRuleException("Cannot cancel an order that has already shipped");
    }
    if (order.getStatus() == OrderStatus.CANCELLED) {
      return OrderResponse.from(order);
    }
    for (OrderItem item : order.getItems()) {
      Product product = item.getProduct();
      product.incrementStock(item.getQuantity());
      productRepository.save(product);
    }
    order.setStatus(OrderStatus.CANCELLED);
    Order saved = orderRepository.save(order);
    log.info("Cancelled order id={} stockRestored=true", saved.getId());
    return OrderResponse.from(saved);
  }

  @Transactional
  public OrderResponse updateStatus(UUID orderId, OrderStatus status) {
    Order order =
        orderRepository
            .findById(orderId)
            .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));
    order.setStatus(status);
    return OrderResponse.from(orderRepository.save(order));
  }
}

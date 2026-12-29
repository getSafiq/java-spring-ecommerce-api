package com.safiq.ecommerce.service;

import com.safiq.ecommerce.domain.Product;
import com.safiq.ecommerce.repository.ProductRepository;
import com.safiq.ecommerce.web.dto.ProductDtos.CreateProductRequest;
import com.safiq.ecommerce.web.dto.ProductDtos.ProductResponse;
import com.safiq.ecommerce.web.dto.ProductDtos.UpdateProductRequest;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductService {

  private final ProductRepository productRepository;

  public ProductService(ProductRepository productRepository) {
    this.productRepository = productRepository;
  }

  @Transactional(readOnly = true)
  public Page<ProductResponse> search(String category, String query, Pageable pageable) {
    String cat = (category == null || category.isBlank()) ? null : category.trim();
    String q = (query == null || query.isBlank()) ? null : query.trim();
    return productRepository.searchActive(cat, q, pageable).map(ProductResponse::from);
  }

  @Transactional(readOnly = true)
  public ProductResponse getById(UUID id) {
    Product product =
        productRepository
            .findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + id));
    return ProductResponse.from(product);
  }

  @Transactional
  public ProductResponse create(CreateProductRequest req) {
    String sku = req.sku().trim().toUpperCase();
    if (productRepository.existsBySku(sku)) {
      throw new BusinessRuleException("Product SKU already exists: " + sku);
    }
    Product saved =
        productRepository.save(
            new Product(
                sku,
                req.name(),
                req.description(),
                req.category(),
                req.price(),
                req.stockQuantity()));
    return ProductResponse.from(saved);
  }

  @Transactional
  public ProductResponse update(UUID id, UpdateProductRequest req) {
    Product product =
        productRepository
            .findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + id));
    product.setName(req.name());
    product.setDescription(req.description());
    product.setCategory(req.category());
    product.setPrice(req.price());
    product.setStockQuantity(req.stockQuantity());
    product.setActive(req.active());
    return ProductResponse.from(productRepository.save(product));
  }

  @Transactional
  public void deactivate(UUID id) {
    Product product =
        productRepository
            .findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + id));
    product.setActive(false);
    productRepository.save(product);
  }
}

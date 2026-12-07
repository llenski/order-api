package com.llenski.orderapi.application.service;

import com.llenski.orderapi.application.dto.CreateProductRequest;
import com.llenski.orderapi.application.dto.ProductResponse;
import com.llenski.orderapi.application.mapper.OrderMapper;
import com.llenski.orderapi.domain.exception.ResourceNotFoundException;
import com.llenski.orderapi.domain.model.Product;
import com.llenski.orderapi.infrastructure.persistence.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ProductService {

    private final ProductRepository repository;

    public ProductService(ProductRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public Page<ProductResponse> findAll(Pageable pageable) {
        return repository.findAll(pageable).map(OrderMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public ProductResponse findById(Long id) {
        return OrderMapper.toResponse(findProduct(id));
    }

    public ProductResponse create(CreateProductRequest request) {
        Product product = new Product(request.name(), request.description(), request.price(), request.stock());
        return OrderMapper.toResponse(repository.save(product));
    }

    public ProductResponse update(Long id, CreateProductRequest request) {
        Product product = findProduct(id);
        product.setName(request.name());
        product.setDescription(request.description());
        product.setPrice(request.price());
        // Stock is managed by orders; it is not changed by a product update.
        return OrderMapper.toResponse(repository.save(product));
    }

    public void deactivate(Long id) {
        Product product = findProduct(id);
        product.setActive(false);
        repository.save(product);
    }

    private Product findProduct(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", id));
    }
}

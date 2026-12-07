package com.llenski.orderapi.infrastructure.persistence;

import com.llenski.orderapi.domain.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {
}

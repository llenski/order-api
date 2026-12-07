package com.llenski.orderapi.infrastructure.persistence;

import com.llenski.orderapi.domain.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    boolean existsByEmail(String email);
}

package com.llenski.orderapi.application.service;

import com.llenski.orderapi.domain.exception.ResourceNotFoundException;
import com.llenski.orderapi.domain.model.Customer;
import com.llenski.orderapi.infrastructure.persistence.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CustomerService {

    private final CustomerRepository repository;

    public CustomerService(CustomerRepository repository) {
        this.repository = repository;
    }

    public Customer create(String name, String email) {
        if (repository.existsByEmail(email)) {
            throw new IllegalArgumentException("Customer already exists with email " + email);
        }
        return repository.save(new Customer(name, email));
    }

    @Transactional(readOnly = true)
    public Customer findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", id));
    }
}

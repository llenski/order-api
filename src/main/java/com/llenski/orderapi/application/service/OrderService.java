package com.llenski.orderapi.application.service;

import com.llenski.orderapi.application.dto.CreateOrderRequest;
import com.llenski.orderapi.application.dto.OrderResponse;
import com.llenski.orderapi.application.mapper.OrderMapper;
import com.llenski.orderapi.domain.exception.InvalidOrderStatusException;
import com.llenski.orderapi.domain.exception.ResourceNotFoundException;
import com.llenski.orderapi.domain.factory.OrderFactory;
import com.llenski.orderapi.domain.model.Customer;
import com.llenski.orderapi.domain.model.Order;
import com.llenski.orderapi.domain.model.OrderStatus;
import com.llenski.orderapi.domain.model.Product;
import com.llenski.orderapi.infrastructure.persistence.CustomerRepository;
import com.llenski.orderapi.infrastructure.persistence.OrderRepository;
import com.llenski.orderapi.infrastructure.persistence.ProductRepository;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Application service (use case layer): orchestrates the flow, owns the transaction.
 * Business rules live in the domain (Order, OrderFactory, DiscountStrategy), not here.
 */
@Service
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final OrderFactory orderFactory;

    public OrderService(OrderRepository orderRepository,
                        CustomerRepository customerRepository,
                        ProductRepository productRepository,
                        OrderFactory orderFactory) {
        this.orderRepository = orderRepository;
        this.customerRepository = customerRepository;
        this.productRepository = productRepository;
        this.orderFactory = orderFactory;
    }

    @Transactional(readOnly = true)
    public Page<OrderResponse> findAll(OrderStatus status, Long customerId, Pageable pageable) {
        Page<Order> page;
        if (status != null) {
            page = orderRepository.findByStatus(status, pageable);
        } else if (customerId != null) {
            page = orderRepository.findByCustomerId(customerId, pageable);
        } else {
            page = orderRepository.findAll(pageable);
        }
        return page.map(OrderMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public OrderResponse findById(Long id) {
        return OrderMapper.toResponse(findOrder(id));
    }

    public OrderResponse create(CreateOrderRequest request) {
        Customer customer = customerRepository.findById(request.customerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer", request.customerId()));
        List<Long> productIds = request.items().stream().map(i -> i.productId()).toList();
        List<Product> products = productRepository.findAllById(productIds);
        Map<Long, Product> productsById = OrderFactory.indexById(products);
        Order order = orderFactory.create(customer, request.items(), productsById);
        // Stock is decremented only after the order is valid, inside the same transaction.
        order.getItems().forEach(item -> item.getProduct().decreaseStock(item.getQuantity()));
        return OrderMapper.toResponse(orderRepository.save(order));
    }

    public OrderResponse changeStatus(Long id, OrderStatus newStatus) {
        Order order = findOrder(id);
        if (!order.getStatus().canTransitionTo(newStatus)) {
            throw new InvalidOrderStatusException(order.getStatus(), newStatus);
        }
        if (newStatus == OrderStatus.CANCELLED) {
            // Cancelling returns the stock.
            order.getItems().forEach(item -> item.getProduct().increaseStock(item.getQuantity()));
        }
        order.transitionTo(newStatus);
        return OrderMapper.toResponse(orderRepository.save(order));
    }

    private Order findOrder(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order", id));
    }
}

package com.llenski.orderapi.api.controller;

import com.llenski.orderapi.api.dto.ChangeOrderStatusRequest;
import com.llenski.orderapi.application.dto.CreateOrderRequest;
import com.llenski.orderapi.application.dto.OrderResponse;
import com.llenski.orderapi.application.service.OrderService;
import com.llenski.orderapi.domain.model.OrderStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/orders")
@Tag(name = "Orders", description = "Order creation, listing and status transitions")
public class OrderController {

    private final OrderService service;

    public OrderController(OrderService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "List orders, optionally filtered by status or customer")
    public Page<OrderResponse> findAll(
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(required = false) Long customerId,
            @PageableDefault(size = 20, sort = "createdAt") Pageable pageable) {
        return service.findAll(status, customerId, pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get one order by id")
    public OrderResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    @Operation(summary = "Create an order: validates stock, snapshots prices, applies discount, decrements stock")
    public ResponseEntity<OrderResponse> create(@Valid @RequestBody CreateOrderRequest request) {
        OrderResponse created = service.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Change order status (CREATED -> PAID -> SHIPPED -> DELIVERED, or CANCELLED)")
    public OrderResponse changeStatus(@PathVariable Long id,
                                      @Valid @RequestBody ChangeOrderStatusRequest request) {
        return service.changeStatus(id, request.status());
    }
}

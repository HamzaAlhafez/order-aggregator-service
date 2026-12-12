package com.company.orderaggregator.controller;

import com.company.orderaggregator.dto.request.CreateCustomerRequest;
import com.company.orderaggregator.dto.request.CreateOrderRequest;
import com.company.orderaggregator.dto.request.UpdateOrderStatusRequest;
import com.company.orderaggregator.dto.response.CustomerOrdersSummaryResponse;
import com.company.orderaggregator.dto.response.CustomerResponse;
import com.company.orderaggregator.dto.response.OrderResponse;
import com.company.orderaggregator.service.OrderAggregatorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class OrderGatewayController {

    private final OrderAggregatorService orderAggregatorService;

    @PostMapping("/customers")
    public ResponseEntity<CustomerResponse> registerCustomer(@Valid @RequestBody CreateCustomerRequest request) {
        log.info("Create customer request");
        CustomerResponse response = orderAggregatorService.registerCustomer(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/orders")
    public ResponseEntity<OrderResponse> placeOrder(@Valid @RequestBody CreateOrderRequest request) {
        log.info("Create order request");
        OrderResponse response = orderAggregatorService.placeOrder(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/customers/{customerId}/orders")
    public ResponseEntity<CustomerOrdersSummaryResponse> getCustomerOrdersSummary(@PathVariable Long customerId) {
        log.info("List orders for customer {}", customerId);
        return ResponseEntity.ok(orderAggregatorService.getCustomerOrdersSummary(customerId));
    }

    @PutMapping("/orders/{orderId}/status")
    public ResponseEntity<OrderResponse> changeOrderStatus(
            @PathVariable Long orderId,
            @Valid @RequestBody UpdateOrderStatusRequest request
    ) {
        log.info("Update status for order {} to {}", orderId, request.getStatus());
        return ResponseEntity.ok(orderAggregatorService.changeOrderStatus(orderId, request));
    }
}
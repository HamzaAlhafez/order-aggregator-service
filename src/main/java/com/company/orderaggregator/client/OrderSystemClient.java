package com.company.orderaggregator.client;

import com.company.orderaggregator.dto.request.CreateCustomerRequest;
import com.company.orderaggregator.dto.request.CreateOrderRequest;
import com.company.orderaggregator.dto.request.UpdateOrderStatusRequest;
import com.company.orderaggregator.dto.response.CustomerResponse;
import com.company.orderaggregator.dto.response.OrderResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;

@Component
@RequiredArgsConstructor
public class OrderSystemClient {

    private final WebClient orderSystemWebClient;

    public CustomerResponse createCustomer(CreateCustomerRequest request) {
        return orderSystemWebClient.post()
                .uri("/internal/customers")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(CustomerResponse.class)
                .block();
    }

    public OrderResponse createOrder(CreateOrderRequest request) {
        return orderSystemWebClient.post()
                .uri("/internal/orders")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(OrderResponse.class)
                .block();
    }

    public List<OrderResponse> getOrdersByCustomerId(Long customerId) {
        return orderSystemWebClient.get()
                .uri("/internal/customers/{customerId}/orders", customerId)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<OrderResponse>>() {})
                .block();
    }

    public OrderResponse updateOrderStatus(Long orderId, UpdateOrderStatusRequest request) {
        return orderSystemWebClient.put()
                .uri("/internal/orders/{orderId}/status", orderId)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(OrderResponse.class)
                .block();
    }
}
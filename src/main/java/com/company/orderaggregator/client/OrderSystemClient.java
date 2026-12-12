package com.company.orderaggregator.client;

import com.company.orderaggregator.dto.request.CreateCustomerRequest;
import com.company.orderaggregator.dto.request.CreateOrderRequest;
import com.company.orderaggregator.dto.request.UpdateOrderStatusRequest;
import com.company.orderaggregator.dto.response.CustomerResponse;
import com.company.orderaggregator.dto.response.ErrorResponse;
import com.company.orderaggregator.dto.response.OrderResponse;
import com.company.orderaggregator.exception.DownstreamServiceException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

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
                .onStatus(HttpStatusCode::isError, this::mapErrorResponse)
                .bodyToMono(CustomerResponse.class)
                .block();
    }

    public OrderResponse createOrder(CreateOrderRequest request) {
        return orderSystemWebClient.post()
                .uri("/internal/orders")
                .bodyValue(request)
                .retrieve()
                .onStatus(HttpStatusCode::isError, this::mapErrorResponse)
                .bodyToMono(OrderResponse.class)
                .block();
    }

    public List<OrderResponse> getOrdersByCustomerId(Long customerId) {
        return orderSystemWebClient.get()
                .uri("/internal/customers/{customerId}/orders", customerId)
                .retrieve()
                .onStatus(HttpStatusCode::isError, this::mapErrorResponse)
                .bodyToFlux(OrderResponse.class)
                .collectList()
                .block();
    }

    public OrderResponse updateOrderStatus(Long orderId, UpdateOrderStatusRequest request) {
        return orderSystemWebClient.put()
                .uri("/internal/orders/{orderId}/status", orderId)
                .bodyValue(request)
                .retrieve()
                .onStatus(HttpStatusCode::isError, this::mapErrorResponse)
                .bodyToMono(OrderResponse.class)
                .block();
    }

    private Mono<? extends Throwable> mapErrorResponse(ClientResponse clientResponse) {
        return clientResponse.bodyToMono(ErrorResponse.class)
                .defaultIfEmpty(ErrorResponse.builder()
                        .message("Downstream service returned status " + clientResponse.statusCode().value())
                        .build())
                .flatMap(errorBody -> Mono.error(
                        new DownstreamServiceException(clientResponse.statusCode(), errorBody.getMessage())
                ));
    }
}
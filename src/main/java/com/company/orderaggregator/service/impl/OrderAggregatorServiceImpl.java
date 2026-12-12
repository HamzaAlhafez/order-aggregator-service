package com.company.orderaggregator.service.impl;

import com.company.orderaggregator.client.OrderSystemClient;
import com.company.orderaggregator.dto.request.CreateCustomerRequest;
import com.company.orderaggregator.dto.request.CreateOrderRequest;
import com.company.orderaggregator.dto.request.UpdateOrderStatusRequest;
import com.company.orderaggregator.dto.response.CustomerOrdersSummaryResponse;
import com.company.orderaggregator.dto.response.CustomerResponse;
import com.company.orderaggregator.dto.response.OrderResponse;
import com.company.orderaggregator.enums.OrderStatus;
import com.company.orderaggregator.service.OrderAggregatorService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderAggregatorServiceImpl implements OrderAggregatorService {

    private final OrderSystemClient orderSystemClient;

    @Override
    public CustomerResponse registerCustomer(CreateCustomerRequest request) {
        return orderSystemClient.createCustomer(request);
    }

    @Override
    public OrderResponse placeOrder(CreateOrderRequest request) {
        return orderSystemClient.createOrder(request);
    }

    @Override
    public CustomerOrdersSummaryResponse getCustomerOrdersSummary(Long customerId) {
        List<OrderResponse> orders = orderSystemClient.getOrdersByCustomerId(customerId);

        int activeOrdersCount = (int) orders.stream()
                .filter(order -> order.getStatus() != OrderStatus.CANCELLED
                        && order.getStatus() != OrderStatus.DELIVERED)
                .count();

        BigDecimal totalSpent = orders.stream()
                .filter(order -> order.getStatus() != OrderStatus.CANCELLED)
                .map(order -> order.getPrice().multiply(BigDecimal.valueOf(order.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return CustomerOrdersSummaryResponse.builder()
                .customerId(customerId)
                .totalOrders(orders.size())
                .activeOrdersCount(activeOrdersCount)
                .totalSpent(totalSpent)
                .orders(orders)
                .build();
    }

    @Override
    public OrderResponse changeOrderStatus(Long orderId, UpdateOrderStatusRequest request) {
        return orderSystemClient.updateOrderStatus(orderId, request);
    }
}
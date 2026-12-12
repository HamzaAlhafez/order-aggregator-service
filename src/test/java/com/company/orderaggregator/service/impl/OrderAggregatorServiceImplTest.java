package com.company.orderaggregator.service.impl;

import com.company.orderaggregator.client.OrderSystemClient;
import com.company.orderaggregator.dto.request.CreateCustomerRequest;
import com.company.orderaggregator.dto.request.CreateOrderRequest;
import com.company.orderaggregator.dto.request.UpdateOrderStatusRequest;
import com.company.orderaggregator.dto.response.CustomerOrdersSummaryResponse;
import com.company.orderaggregator.dto.response.CustomerResponse;
import com.company.orderaggregator.dto.response.OrderResponse;
import com.company.orderaggregator.enums.OrderStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderAggregatorServiceImplTest {

    @Mock
    private OrderSystemClient orderSystemClient;

    @InjectMocks
    private OrderAggregatorServiceImpl orderAggregatorService;

    @Test
    void registerCustomer_DelegatesToClientAndReturnsResponse() {
        CreateCustomerRequest request = CreateCustomerRequest.builder()
                .fullName("Hamza Alhafez")
                .email("hamza@example.com")
                .phone("+963999111222")
                .build();

        CustomerResponse expectedResponse = CustomerResponse.builder()
                .id(1L)
                .fullName("Hamza Alhafez")
                .email("hamza@example.com")
                .phone("+963999111222")
                .createdAt(LocalDateTime.now())
                .build();

        when(orderSystemClient.createCustomer(request)).thenReturn(expectedResponse);

        CustomerResponse actualResponse = orderAggregatorService.registerCustomer(request);

        assertNotNull(actualResponse);
        assertEquals(1L, actualResponse.getId());
        assertEquals("hamza@example.com", actualResponse.getEmail());
        verify(orderSystemClient).createCustomer(request);
    }

    @Test
    void placeOrder_DelegatesToClientAndReturnsCreatedOrder() {
        CreateOrderRequest request = CreateOrderRequest.builder()
                .customerId(1L)
                .productName("Mechanical Keyboard")
                .quantity(2)
                .price(new BigDecimal("120.00"))
                .build();

        OrderResponse expectedResponse = OrderResponse.builder()
                .id(10L)
                .customerId(1L)
                .productName("Mechanical Keyboard")
                .quantity(2)
                .price(new BigDecimal("120.00"))
                .status(OrderStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .build();

        when(orderSystemClient.createOrder(request)).thenReturn(expectedResponse);

        OrderResponse actualResponse = orderAggregatorService.placeOrder(request);

        assertNotNull(actualResponse);
        assertEquals(10L, actualResponse.getId());
        assertEquals(OrderStatus.PENDING, actualResponse.getStatus());
        verify(orderSystemClient).createOrder(request);
    }

    @Test
    void getCustomerOrdersSummary_CalculatesTotalsAndExcludesCancelledOrders() {
        Long customerId = 1L;
        List<OrderResponse> mockOrders = List.of(
                OrderResponse.builder()
                        .id(101L)
                        .customerId(customerId)
                        .productName("Monitor")
                        .quantity(1)
                        .price(new BigDecimal("400.00"))
                        .status(OrderStatus.DELIVERED)
                        .createdAt(LocalDateTime.now())
                        .build(),
                OrderResponse.builder()
                        .id(102L)
                        .customerId(customerId)
                        .productName("Keyboard")
                        .quantity(2)
                        .price(new BigDecimal("100.00"))
                        .status(OrderStatus.PENDING)
                        .createdAt(LocalDateTime.now())
                        .build(),
                OrderResponse.builder()
                        .id(103L)
                        .customerId(customerId)
                        .productName("USB Hub")
                        .quantity(1)
                        .price(new BigDecimal("50.00"))
                        .status(OrderStatus.CONFIRMED)
                        .createdAt(LocalDateTime.now())
                        .build(),
                OrderResponse.builder()
                        .id(104L)
                        .customerId(customerId)
                        .productName("Mouse")
                        .quantity(1)
                        .price(new BigDecimal("30.00"))
                        .status(OrderStatus.CANCELLED)
                        .createdAt(LocalDateTime.now())
                        .build()
        );

        when(orderSystemClient.getOrdersByCustomerId(customerId)).thenReturn(mockOrders);

        CustomerOrdersSummaryResponse summary = orderAggregatorService.getCustomerOrdersSummary(customerId);

        assertNotNull(summary);
        assertEquals(customerId, summary.getCustomerId());
        assertEquals(4, summary.getTotalOrders());
        assertEquals(2, summary.getActiveOrdersCount());
        assertEquals(new BigDecimal("650.00"), summary.getTotalSpent());
        verify(orderSystemClient).getOrdersByCustomerId(customerId);
    }

    @Test
    void getCustomerOrdersSummary_WhenCustomerHasNoOrders_ReturnsZeroTotals() {
        Long customerId = 2L;
        when(orderSystemClient.getOrdersByCustomerId(customerId)).thenReturn(List.of());

        CustomerOrdersSummaryResponse summary = orderAggregatorService.getCustomerOrdersSummary(customerId);

        assertNotNull(summary);
        assertEquals(customerId, summary.getCustomerId());
        assertEquals(0, summary.getTotalOrders());
        assertEquals(0, summary.getActiveOrdersCount());
        assertEquals(BigDecimal.ZERO, summary.getTotalSpent());
        verify(orderSystemClient).getOrdersByCustomerId(customerId);
    }

    @Test
    void changeOrderStatus_DelegatesToClientAndReturnsUpdatedOrder() {
        Long orderId = 10L;
        UpdateOrderStatusRequest request = new UpdateOrderStatusRequest(OrderStatus.CONFIRMED);

        OrderResponse expectedResponse = OrderResponse.builder()
                .id(orderId)
                .customerId(1L)
                .productName("Mechanical Keyboard")
                .quantity(2)
                .price(new BigDecimal("120.00"))
                .status(OrderStatus.CONFIRMED)
                .createdAt(LocalDateTime.now())
                .build();

        when(orderSystemClient.updateOrderStatus(orderId, request)).thenReturn(expectedResponse);

        OrderResponse actualResponse = orderAggregatorService.changeOrderStatus(orderId, request);

        assertNotNull(actualResponse);
        assertEquals(OrderStatus.CONFIRMED, actualResponse.getStatus());
        verify(orderSystemClient).updateOrderStatus(orderId, request);
    }
}
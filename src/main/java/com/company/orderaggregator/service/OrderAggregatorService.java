package com.company.orderaggregator.service;

import com.company.orderaggregator.dto.request.CreateCustomerRequest;
import com.company.orderaggregator.dto.request.CreateOrderRequest;
import com.company.orderaggregator.dto.request.UpdateOrderStatusRequest;
import com.company.orderaggregator.dto.response.CustomerOrdersSummaryResponse;
import com.company.orderaggregator.dto.response.CustomerResponse;
import com.company.orderaggregator.dto.response.OrderResponse;

public interface OrderAggregatorService {
    CustomerResponse registerCustomer(CreateCustomerRequest request);

    OrderResponse placeOrder(CreateOrderRequest request);

    CustomerOrdersSummaryResponse getCustomerOrdersSummary(Long customerId);

    OrderResponse changeOrderStatus(Long orderId, UpdateOrderStatusRequest request);
}

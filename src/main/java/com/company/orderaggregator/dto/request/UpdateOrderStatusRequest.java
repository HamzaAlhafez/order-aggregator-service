package com.company.orderaggregator.dto.request;

import com.company.orderaggregator.enums.OrderStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;


@Getter
public class UpdateOrderStatusRequest {
    @NotNull(message = "Order status is required")
    private OrderStatus status;
}

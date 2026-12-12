package com.company.orderaggregator.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerOrdersSummaryResponse {
    private Long customerId;
    private int totalOrders;
    private int activeOrdersCount;
    private BigDecimal totalSpent;
    private List<OrderResponse> orders;
}

package com.myshop.shop.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.myshop.shop.modelling.OrderStatus;

public record OrderResponse( Long orderId,
    OrderStatus status,
    BigDecimal totalAmount,
    LocalDateTime createdAt,
    List<OrderItemResponse> items) {
}

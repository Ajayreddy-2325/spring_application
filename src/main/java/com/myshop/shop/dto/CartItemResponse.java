package com.myshop.shop.dto;

import java.math.BigDecimal;

public record CartItemResponse(
        Long id,
        Long productId,
        String productName,
        double price,
        int quantity,
        BigDecimal subtotal) {
}

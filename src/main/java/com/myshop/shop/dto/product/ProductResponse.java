package com.myshop.shop.dto.product;

import java.math.BigDecimal;

public record ProductResponse(
    Long id,
    String name,
    BigDecimal price,
    Integer stock,
    String description
) {}

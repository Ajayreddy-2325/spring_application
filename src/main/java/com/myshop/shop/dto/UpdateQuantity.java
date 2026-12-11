package com.myshop.shop.dto;

import jakarta.validation.constraints.Positive;

public record UpdateQuantity(@Positive int quantity) {
    
}

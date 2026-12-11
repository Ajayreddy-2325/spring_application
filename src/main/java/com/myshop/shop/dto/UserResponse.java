package com.myshop.shop.dto;

import com.myshop.shop.modelling.Role;

public record UserResponse( Long id,
    String name,
    String email,
    Role role) {
    
}

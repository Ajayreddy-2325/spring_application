package com.myshop.shop.controller;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.myshop.shop.dto.LoginRequest;
import com.myshop.shop.dto.LoginResponse;
import com.myshop.shop.dto.RequestResponse;
import com.myshop.shop.dto.UserResponse;
import com.myshop.shop.services.AuthService;

import jakarta.validation.Valid;

@RestController 
@RequestMapping("/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }
    @PostMapping("/register")
    @ResponseStatus (HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody RequestResponse request){
        return authService.register(request);
    }
     @GetMapping("/me")
    public String currentUser(Authentication authentication) {
        return authentication.getName();
    }
    @PostMapping("/login")
public LoginResponse login(
        @Valid @RequestBody LoginRequest request) {

    return authService.login(request);
}
}

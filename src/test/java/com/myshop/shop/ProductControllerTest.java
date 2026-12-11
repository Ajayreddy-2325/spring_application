package com.myshop.shop;

import com.myshop.shop.controller.ProductController;
import com.myshop.shop.dto.product.ProductRequest;
import com.myshop.shop.dto.product.ProductResponse;
import com.myshop.shop.services.products;
import tools.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import org.springframework.http.MediaType;

import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductController.class)
@AutoConfigureMockMvc(addFilters = false)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private products productService;

    @Test
    void shouldCreateProduct() throws Exception {

        ProductRequest request = new ProductRequest(
            "Gaming Mouse",
            new java.math.BigDecimal("1200"),
            20,
            "Wireless gaming mouse"
        );

        ProductResponse response = new ProductResponse(
            1L,
            "Gaming Mouse",
            new java.math.BigDecimal("1200"),
            20,
            "Wireless gaming mouse"
        );

        when(productService.addProduct(request))
            .thenReturn(response);

        mockMvc.perform(
                post("/products")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request))
            )
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.name").value("Gaming Mouse"));
    }
}

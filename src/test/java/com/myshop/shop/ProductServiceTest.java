package com.myshop.shop;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import com.myshop.shop.dto.product.ProductMapper;
import com.myshop.shop.dto.product.ProductResponse;
import com.myshop.shop.modelling.Product;
import com.myshop.shop.repository.repository;
import com.myshop.shop.services.products;

@ExtendWith(MockitoExtension.class)
public class ProductServiceTest {
    @Mock
    private repository productRepository;

    @Mock
    private ProductMapper productMapper;

    @InjectMocks
    private products productService;

    @Test
    void shouldReturnProductWhenIdExists() {

        Product product = new Product();

        product.setId(1L);
        product.setName("Gaming Mouse");

        when(productRepository.findById(1L))
            .thenReturn(Optional.of(product));

        ProductResponse response = new ProductResponse(1L, "Gaming Mouse", null, 0, "");
        when(productMapper.toResponse(product)).thenReturn(response);

        ProductResponse result = productService.getProductById(1L);

        assertNotNull(result);
        assertEquals(1L, result.id());
        assertEquals("Gaming Mouse", result.name());

        verify(productRepository).findById(1L);
    }
    @Test
void shouldThrowExceptionWhenProductDoesNotExist() {

    when(productRepository.findById(100L))
        .thenReturn(Optional.empty());

    assertThrows(
        ResponseStatusException.class,
        () -> productService.getProductById(100L)
    );

    verify(productRepository).findById(100L);
}
}

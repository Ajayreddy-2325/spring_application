package com.myshop.shop.dto.product;

import org.springframework.stereotype.Component;
import com.myshop.shop.modelling.*;

@Component
public class ProductMapper {

    // Convert incoming request DTO into a Product entity
    public Product toEntity(ProductRequest request) {

        Product product = new Product();

        product.setName(request.name());
        product.setPrice(request.price().doubleValue());
        product.setStock(request.stock());
        product.setDescription(request.description());

        return product;
    }

    // Convert Product entity into outgoing response DTO
    public ProductResponse toResponse(Product product) {

        return new ProductResponse(
            product.getId(),
            product.getName(),
            java.math.BigDecimal.valueOf(product.getPrice()),
            product.getStock(),
            product.getDescription()
        );
    }
}

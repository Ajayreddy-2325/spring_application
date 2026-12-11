package com.myshop.shop.services;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.myshop.shop.dto.product.ProductMapper;
import com.myshop.shop.dto.product.ProductRequest;
import com.myshop.shop.dto.product.ProductResponse;
import com.myshop.shop.modelling.Product;
import com.myshop.shop.repository.repository;
import com.myshop.shop.specification.ProductSpecification;

@Service
public class products {
    private static final List<String> ALLOWED_SORT_FIELDS = List.of("id", "name", "price", "stock");

    private final repository productRepository;
    private final ProductMapper productMapper;

    public products(repository productRepository, ProductMapper productMapper) {
        this.productRepository = productRepository;
        this.productMapper = productMapper;
    }

    public Page<ProductResponse> getAllProducts(int page, int size, String sortBy, String direction) {
        validatePagingAndSort(page, size, sortBy, direction);
        Pageable pageable = PageRequest.of(page, size, buildSort(sortBy, direction));
        return productRepository.findAll(pageable).map(productMapper::toResponse);
    }

    public Page<ProductResponse> searchProducts(
            String name, Double minPrice, Double maxPrice,
            int page, int size, String sortBy, String direction) {
        validatePagingAndSort(page, size, sortBy, direction);
        if (minPrice != null && minPrice < 0 || maxPrice != null && maxPrice < 0
                || minPrice != null && maxPrice != null && minPrice > maxPrice) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid price range");
        }

        Specification<Product> specification = (root, query, criteriaBuilder) -> criteriaBuilder.conjunction();
        if (name != null && !name.isBlank()) {
            specification = specification.and(ProductSpecification.nameContains(name.trim()));
        }
        if (minPrice != null) {
            specification = specification.and(ProductSpecification.priceGreaterThanOrEqualTo(minPrice));
        }
        if (maxPrice != null) {
            specification = specification.and(ProductSpecification.priceLessThanOrEqualTo(maxPrice));
        }

        Pageable pageable = PageRequest.of(page, size, buildSort(sortBy, direction));
        return productRepository.findAll(specification, pageable).map(productMapper::toResponse);
    }

    public ProductResponse getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Product not found with ID: " + id));
        return productMapper.toResponse(product);
    }

    public ProductResponse addProduct(ProductRequest request) {
        Product product = productMapper.toEntity(request);
        product.setId(null);
        return productMapper.toResponse(productRepository.save(product));
    }

    public ProductResponse updateProduct(Long id, ProductRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Product not found with ID: " + id));
        product.setName(request.name());
        product.setPrice(request.price().doubleValue());
        product.setStock(request.stock());
        product.setDescription(request.description());
        return productMapper.toResponse(productRepository.save(product));
    }

    public void deleteProduct(Long id) {
        if (!productRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found with ID: " + id);
        }
        productRepository.deleteById(id);
    }

    public List<ProductResponse> filterByPrice(double minPrice, double maxPrice) {
        if (minPrice < 0 || maxPrice < minPrice) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid price range");
        }
        return productRepository.findByPriceBetween(minPrice, maxPrice)
                .stream().map(productMapper::toResponse).toList();
    }

    public List<ProductResponse> getSortedProducts(String sortBy) {
        if (!List.of("name", "price", "stock").contains(sortBy)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unsupported sort field");
        }
        return productRepository.findAll(Sort.by(Sort.Direction.ASC, sortBy))
                .stream().map(productMapper::toResponse).toList();
    }

    private void validatePagingAndSort(int page, int size, String sortBy, String direction) {
        if (page < 0 || size < 1 || size > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Page must be non-negative and size must be between 1 and 100");
        }
        if (!ALLOWED_SORT_FIELDS.contains(sortBy)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid sort field");
        }
        if (!"asc".equalsIgnoreCase(direction) && !"desc".equalsIgnoreCase(direction)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Direction must be asc or desc");
        }
    }

    private Sort buildSort(String sortBy, String direction) {
        return "desc".equalsIgnoreCase(direction)
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();
    }
}

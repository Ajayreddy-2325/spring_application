package com.myshop.shop.services;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.myshop.shop.dto.CartItemRequest;
import com.myshop.shop.dto.CartItemResponse;
import com.myshop.shop.dto.CartResponse;
import com.myshop.shop.dto.UpdateQuantity;
import com.myshop.shop.modelling.AppUser;
import com.myshop.shop.modelling.Cart;
import com.myshop.shop.modelling.CartItem;
import com.myshop.shop.modelling.Product;
import com.myshop.shop.repository.CartItemRepo;
import com.myshop.shop.repository.CartRepository;
import com.myshop.shop.repository.repository;

@Service
public class CartService {
    private final CartRepository cartRepository;
    private final CartItemRepo cartItemRepo;
    private final repository productRepository;
    private final CurrentUserService currentUserService;

  public CartService(
        CartRepository cartRepository,
        CartItemRepo itemRepository,
        repository productRepository,
        CurrentUserService currentUserService) {

    this.cartRepository = cartRepository;
    this.cartItemRepo = itemRepository;
    this.productRepository = productRepository;
    this.currentUserService = currentUserService;
}

   private Cart getOrCreateCart() {

    AppUser user = currentUserService.getCurrentUser();

    return cartRepository.findByUserId(user.getId())
            .orElseGet(() -> {

                Cart cart = new Cart();
                cart.setUser(user);

                return cartRepository.save(cart);
            });
}

    @Transactional
    public CartResponse addItem(CartItemRequest request) {
        Cart cart = getOrCreateCart();
        Product product = productRepository.findById(request.productId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Product not found"));

        CartItem item = cartItemRepo.findByCartIdAndProductId(cart.getId(), product.getId())
                .orElseGet(() -> {
                    CartItem newItem = new CartItem();
                    newItem.setCart(cart);
                    newItem.setProduct(product);
                    newItem.setQuantity(0);
                    return newItem;
                });

        item.setQuantity(item.getQuantity() + request.quantity());
        cartItemRepo.save(item);
        return buildCartResponse(cart);
    }

  @Transactional
public CartResponse getCart() {

    Cart cart = getOrCreateCart();

    return buildCartResponse(cart);
}

    @Transactional
    public CartResponse updateQuantity(Long itemId, UpdateQuantity request) {
        Cart cart = getOrCreateCart();
        CartItem item = findCartItem(cart, itemId);
        item.setQuantity(request.quantity());
        cartItemRepo.save(item);
        return buildCartResponse(cart);
        
    }

    @Transactional
    public void removeItem(Long itemId) {
        Cart cart = getOrCreateCart();
        cartItemRepo.delete(findCartItem(cart, itemId));
    }

    @Transactional
    public void clearCart() {
        Cart cart = getOrCreateCart();
        List<CartItem> items = cartItemRepo.findByCartId(cart.getId());
        cartItemRepo.deleteAll(items);
    }

    private CartItem findCartItem(Cart cart, Long itemId) {
        CartItem item = cartItemRepo.findById(itemId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Cart item not found"));
        if (!item.getCart().getId().equals(cart.getId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Cart item not found");
        }
        return item;
    }

    private CartResponse buildCartResponse(Cart cart) {
        List<CartItemResponse> items = cartItemRepo.findByCartId(cart.getId())
                .stream()
                .map(item -> {
                    Product product = item.getProduct();
                    BigDecimal subtotal = BigDecimal.valueOf(product.getPrice())
                            .multiply(BigDecimal.valueOf(item.getQuantity()));
                    return new CartItemResponse(
                            item.getId(),
                            product.getId(),
                            product.getName(),
                            product.getPrice(),
                            item.getQuantity(),
                            subtotal);
                })
                .toList();

        BigDecimal total = items.stream()
                .map(CartItemResponse::subtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new CartResponse(cart.getId(), items, total);
    }
}

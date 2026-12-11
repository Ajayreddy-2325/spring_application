package com.myshop.shop.repository;
import com.myshop.shop.modelling.Order;
import org.springframework.data.jpa.repository.JpaRepository;
public interface OrderRepository extends JpaRepository<Order,Long> {
    java.util.Optional<Order> findByIdAndUserId(Long id, Long userId);
}

package com.myshop.shop.modelling;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity 
@Table (name = "orders")
public class Order {
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(jakarta.persistence.EnumType.STRING)
    @Column (nullable = false)
    private OrderStatus status;

    @Column (nullable = false,precision = 12, scale = 2)
    private BigDecimal totalAmount;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private AppUser user;

    @OneToMany(
            mappedBy = "order",
            cascade = CascadeType.ALL,
            orphanRemoval = true)
    private List<OrderItem> items = new ArrayList<>();

    public AppUser getUser() {
        return user;
    }

    public void setUser(AppUser user) {
        this.user = user;
    }

    public Order(){

    }

    public Long getId(){
        return id;
    }
    public OrderStatus getStatus(){
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }
     public BigDecimal getTotalAmount() {
        return totalAmount;
    }
     public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

     public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
     public List<OrderItem> getItems() {
        return items;
    }
    public void addItem(OrderItem item) {
        items.add(item);
        item.setOrder(this);
    }

}

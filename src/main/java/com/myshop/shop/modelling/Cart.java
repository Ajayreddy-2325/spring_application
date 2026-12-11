package com.myshop.shop.modelling;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "carts")
public class Cart {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToMany(mappedBy = "cart", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CartItem> items = new ArrayList<>();
    @OneToOne(fetch = FetchType.LAZY)
@JoinColumn(
    name = "user_id",
    nullable = false,
    unique = true
)
private AppUser user;

public AppUser getUser() {
    return user;
}

public void setUser(AppUser user) {
    this.user = user;
}

    public Cart() {
    }

    public Long getId() {
        return id;
    }

    public List<CartItem> getItems() {
        return items;
    }
}

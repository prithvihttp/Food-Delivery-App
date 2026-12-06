package com.fooddelivery.cart;

import com.fooddelivery.auth.User;
import com.fooddelivery.food.Food;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.*;

@Entity
@Table(name = "carts")
public class Cart {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @OneToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;
    @Column(name = "coupon_code")
    private String couponCode;
    @OneToMany(mappedBy = "cart", cascade = CascadeType.ALL, orphanRemoval = true)
    private final Set<CartItem> items = new HashSet<>();
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Cart() {}
    public Cart(User user) { this.user = user; }

    @PrePersist @PreUpdate
    void touch() { updatedAt = Instant.now(); }

    public Long getId() { return id; }
    public String getCouponCode() { return couponCode; }
    public Set<CartItem> getItems() { return items; }
    public void setCouponCode(String couponCode) { this.couponCode = couponCode; }
}

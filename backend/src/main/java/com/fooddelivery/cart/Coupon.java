package com.fooddelivery.cart;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "coupons")
public class Coupon {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true)
    private String code;
    @Column(name = "discount_percent", nullable = false)
    private BigDecimal discountPercent;
    @Column(name = "minimum_order", nullable = false)
    private BigDecimal minimumOrder;
    @Column(name = "expires_at")
    private Instant expiresAt;
    @Column(nullable = false)
    private boolean active;

    protected Coupon() {}
    public String getCode() { return code; }
    public BigDecimal getDiscountPercent() { return discountPercent; }
    public BigDecimal getMinimumOrder() { return minimumOrder; }
    public boolean isUsable(Instant now) {
        return active && (expiresAt == null || expiresAt.isAfter(now));
    }
}

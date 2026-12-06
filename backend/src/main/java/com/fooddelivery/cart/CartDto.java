package com.fooddelivery.cart;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.List;

public final class CartDto {
    private CartDto() {}

    public record ItemRequest(@Positive long foodId, @Min(1) @Max(20) int quantity) {}
    public record CouponRequest(@NotBlank @Size(max = 50) String code) {}
    public record ItemResponse(long id, String name, String imageUrl, BigDecimal unitPrice,
                               int quantity, BigDecimal lineTotal) {}
    public record Response(List<ItemResponse> items, BigDecimal subtotal,
                           BigDecimal discount, BigDecimal deliveryCharge,
                           BigDecimal tax, BigDecimal total, String couponCode) {}
}

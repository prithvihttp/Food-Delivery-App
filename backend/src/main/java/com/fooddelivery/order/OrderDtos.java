package com.fooddelivery.order;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public final class OrderDtos {
    private OrderDtos(){}
    public record CreateRequest(@Positive long addressId,
                                @NotBlank @Size(max=100) String idempotencyKey,
                                @NotNull PaymentMethod paymentMethod) {}
    public record ItemResponse(String name, BigDecimal unitPrice, int quantity, BigDecimal lineTotal){}
    public record Response(long id, String orderNumber, String status, String paymentStatus,
                           BigDecimal subtotal, BigDecimal discount, BigDecimal deliveryCharge,
                           BigDecimal tax, BigDecimal total, Instant createdAt,
                           List<ItemResponse> items){}
    public record StatusRequest(@NotNull OrderStatus status){}
}

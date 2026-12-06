package com.fooddelivery.delivery;

import jakarta.validation.constraints.Positive;

public final class DeliveryDtos{
    private DeliveryDtos(){}
    public record AssignRequest(@Positive long orderId,@Positive long partnerId){}
    public record StatusRequest(DeliveryStatus status){}
    public record Response(long id,long orderId,String orderNumber,String status,
                           String customerEmail,String address){}
}

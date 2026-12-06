package com.fooddelivery.payment;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public final class PaymentDtos{
    private PaymentDtos(){}
    public record CreateRequest(@Positive long orderId,@NotBlank String method){}
    public record VerifyRequest(@Positive long orderId,@NotBlank String razorpayOrderId,@NotBlank String razorpayPaymentId,@NotBlank String signature){}
    public record Response(long id,long orderId,String provider,String status,BigDecimal amount,
                           String razorpayKeyId,String razorpayOrderId){}
}

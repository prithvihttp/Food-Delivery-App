package com.fooddelivery.payment;

import com.fooddelivery.auth.User;

public interface PaymentService{
    PaymentDtos.Response create(User user,PaymentDtos.CreateRequest request);
    PaymentDtos.Response verify(User user,PaymentDtos.VerifyRequest request);
}

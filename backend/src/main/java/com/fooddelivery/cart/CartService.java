package com.fooddelivery.cart;

import com.fooddelivery.auth.User;

public interface CartService {
    CartDto.Response get(User user);
    CartDto.Response add(User user, CartDto.ItemRequest request);
    CartDto.Response update(User user, long foodId, int quantity);
    CartDto.Response remove(User user, long foodId);
    CartDto.Response applyCoupon(User user, String code);
}

package com.fooddelivery.cart;

import com.fooddelivery.auth.User;
import com.fooddelivery.auth.UserRepository;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/cart")
public class CartController {
    private final CartService cartService;
    private final UserRepository users;

    public CartController(CartService cartService, UserRepository users) {
        this.cartService = cartService;
        this.users = users;
    }

    @GetMapping
    public CartDto.Response get(Authentication authentication) {
        return cartService.get(currentUser(authentication));
    }

    @PostMapping("/items")
    public CartDto.Response add(Authentication authentication, @Valid @RequestBody CartDto.ItemRequest request) {
        return cartService.add(currentUser(authentication), request);
    }

    @PatchMapping("/items/{foodId}")
    public CartDto.Response update(Authentication authentication, @PathVariable long foodId,
                                   @RequestParam @jakarta.validation.constraints.Min(1) int quantity) {
        return cartService.update(currentUser(authentication), foodId, quantity);
    }

    @DeleteMapping("/items/{foodId}")
    public CartDto.Response remove(Authentication authentication, @PathVariable long foodId) {
        return cartService.remove(currentUser(authentication), foodId);
    }

    @PostMapping("/coupon")
    public CartDto.Response applyCoupon(Authentication authentication,
                                        @Valid @RequestBody CartDto.CouponRequest request) {
        return cartService.applyCoupon(currentUser(authentication), request.code());
    }

    private User currentUser(Authentication authentication) {
        return users.findByEmailIgnoreCase(authentication.getName()).orElseThrow();
    }
}

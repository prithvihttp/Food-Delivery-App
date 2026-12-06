package com.fooddelivery.cart;

import com.fooddelivery.auth.User;
import com.fooddelivery.food.Food;
import com.fooddelivery.food.FoodRepository;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.*;
import java.time.Instant;
import java.util.*;

@Service
@Transactional
public class CartServiceImpl implements CartService {
    private final CartRepository carts;
    private final FoodRepository foods;
    private final CouponRepository coupons;

    public CartServiceImpl(CartRepository carts, FoodRepository foods, CouponRepository coupons) {
        this.carts = carts;
        this.foods = foods;
        this.coupons = coupons;
    }

    @Override
    public CartDto.Response get(User user) {
        return toResponse(carts.findByUser(user).orElseGet(() -> carts.save(new Cart(user))));
    }

    @Override
    public CartDto.Response add(User user, CartDto.ItemRequest request) {
        Cart cart = carts.findByUser(user).orElseGet(() -> carts.save(new Cart(user)));
        Food food = foods.findById(request.foodId())
                .filter(Food::isAvailable)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Food is unavailable"));
        Optional<CartItem> existing = cart.getItems().stream()
                .filter(item -> item.getFood().getId().equals(food.getId())).findFirst();
        if (existing.isPresent()) {
            existing.get().setQuantity(Math.min(20, existing.get().getQuantity() + request.quantity()));
        } else {
            cart.getItems().add(new CartItem(cart, food, request.quantity()));
        }
        carts.save(cart);
        return toResponse(cart);
    }

    @Override
    public CartDto.Response update(User user, long foodId, int quantity) {
        Cart cart = carts.findByUser(user).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cart not found"));
        CartItem item = cart.getItems().stream()
                .filter(candidate -> candidate.getFood().getId() == foodId)
                .findFirst().orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cart item not found"));
        item.setQuantity(quantity);
        return toResponse(carts.save(cart));
    }

    @Override
    public CartDto.Response remove(User user, long foodId) {
        Cart cart = carts.findByUser(user).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cart not found"));
        cart.getItems().removeIf(item -> item.getFood().getId() == foodId);
        return toResponse(carts.save(cart));
    }

    @Override
    public CartDto.Response applyCoupon(User user, String code) {
        Cart cart = carts.findByUser(user).orElseGet(() -> carts.save(new Cart(user)));
        BigDecimal subtotal = subtotal(cart);
        Coupon coupon = coupons.findByCodeIgnoreCaseAndActiveTrue(code.trim())
                .filter(candidate -> candidate.isUsable(Instant.now()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid or expired coupon"));
        if (subtotal.compareTo(coupon.getMinimumOrder()) < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Minimum order for this coupon is " + coupon.getMinimumOrder());
        }
        cart.setCouponCode(coupon.getCode());
        return toResponse(carts.save(cart));
    }

    private CartDto.Response toResponse(Cart cart) {
        List<CartDto.ItemResponse> items = cart.getItems().stream()
                .sorted(Comparator.comparing(item -> item.getFood().getName()))
                .map(item -> {
                    BigDecimal line = item.getFood().getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
                    return new CartDto.ItemResponse(item.getFood().getId(), item.getFood().getName(),
                            item.getFood().getImageUrl(), item.getFood().getPrice(),
                            item.getQuantity(), line);
                }).toList();
        BigDecimal subtotal = subtotal(cart);
        BigDecimal discount = discount(cart, subtotal);
        BigDecimal delivery = subtotal.compareTo(BigDecimal.ZERO) == 0 ? BigDecimal.ZERO
                : (subtotal.compareTo(new BigDecimal("499")) >= 0 ? BigDecimal.ZERO : new BigDecimal("49"));
        BigDecimal taxable = subtotal.subtract(discount);
        BigDecimal tax = taxable.multiply(new BigDecimal("0.05")).setScale(2, RoundingMode.HALF_UP);
        BigDecimal total = taxable.add(delivery).add(tax).setScale(2, RoundingMode.HALF_UP);
        return new CartDto.Response(items, subtotal, discount, delivery, tax, total, cart.getCouponCode());
    }

    private BigDecimal subtotal(Cart cart) {
        return cart.getItems().stream()
                .map(item -> item.getFood().getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal discount(Cart cart, BigDecimal subtotal) {
        if (cart.getCouponCode() == null) return BigDecimal.ZERO;
        return coupons.findByCodeIgnoreCaseAndActiveTrue(cart.getCouponCode())
                .filter(coupon -> coupon.isUsable(Instant.now()) && subtotal.compareTo(coupon.getMinimumOrder()) >= 0)
                .map(coupon -> subtotal.multiply(coupon.getDiscountPercent())
                        .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP))
                .orElse(BigDecimal.ZERO);
    }
}

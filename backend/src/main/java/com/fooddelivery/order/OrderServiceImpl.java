package com.fooddelivery.order;

import com.fooddelivery.auth.User;
import com.fooddelivery.cart.*;
import com.fooddelivery.customer.AddressRepository;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.math.*;
import java.time.Instant;

@Service
@Transactional
public class OrderServiceImpl implements OrderService {
    private final OrderRepository orders;
    private final CartRepository carts;
    private final AddressRepository addresses;
    private final CouponRepository coupons;
    private final OrderMapper mapper;

    public OrderServiceImpl(OrderRepository orders, CartRepository carts,
                            AddressRepository addresses, CouponRepository coupons,
                            OrderMapper mapper) {
        this.orders=orders; this.carts=carts; this.addresses=addresses;
        this.coupons=coupons; this.mapper=mapper;
    }

    @Override
    public OrderDtos.Response create(User user, OrderDtos.CreateRequest request) {
        return orders.findByIdempotencyKey(request.idempotencyKey())
            .filter(order -> order.getCustomer().getId().equals(user.getId()))
            .map(mapper::toResponse)
            .orElseGet(() -> createNew(user, request));
    }

    private OrderDtos.Response createNew(User user, OrderDtos.CreateRequest request) {
        Cart cart=carts.findByUser(user).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.BAD_REQUEST,"Cart is empty"));
        if(cart.getItems().isEmpty()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Cart is empty");
        var address=addresses.findById(request.addressId())
            .filter(candidate -> candidate.getUser().getId().equals(user.getId()))
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,"Address not found"));
        BigDecimal subtotal=cart.getItems().stream()
            .map(item->item.getFood().getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
            .reduce(BigDecimal.ZERO,BigDecimal::add).setScale(2,RoundingMode.HALF_UP);
        BigDecimal discount=calculateDiscount(cart.getCouponCode(),subtotal);
        BigDecimal delivery=subtotal.compareTo(new BigDecimal("499"))>=0 ? BigDecimal.ZERO : new BigDecimal("49");
        BigDecimal tax=subtotal.subtract(discount).multiply(new BigDecimal("0.05"))
            .setScale(2,RoundingMode.HALF_UP);
        BigDecimal total=subtotal.subtract(discount).add(delivery).add(tax).setScale(2,RoundingMode.HALF_UP);
        FoodOrder order=new FoodOrder(user,address,request.paymentMethod(),request.idempotencyKey(),
            subtotal,discount,delivery,tax,total,cart.getCouponCode());
        cart.getItems().forEach(item -> {
            OrderItem orderItem=new OrderItem(order,item.getFood());
            orderItem.setQuantity(item.getQuantity());
            order.getItems().add(orderItem);
        });
        cart.getItems().clear();
        carts.save(cart);
        return mapper.toResponse(orders.save(order));
    }


    private BigDecimal calculateDiscount(String code, BigDecimal subtotal) {
        if(code==null)return BigDecimal.ZERO;
        return coupons.findByCodeIgnoreCaseAndActiveTrue(code)
            .filter(coupon->coupon.isUsable(Instant.now())&&subtotal.compareTo(coupon.getMinimumOrder())>=0)
            .map(coupon->subtotal.multiply(coupon.getDiscountPercent())
                .divide(new BigDecimal("100"),2,RoundingMode.HALF_UP))
            .orElse(BigDecimal.ZERO);
    }

    @Override
    public Page<OrderDtos.Response> history(User user,int page,int size){
        return orders.findByCustomerOrderByCreatedAtDesc(user,
            PageRequest.of(Math.max(page,0),Math.min(Math.max(size,1),50)))
            .map(mapper::toResponse);
    }

    @Override
    public OrderDtos.Response cancel(User user,long orderId){
        FoodOrder order=orders.findById(orderId).filter(candidate ->
            candidate.getCustomer().getId().equals(user.getId()))
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Order not found"));
        try{order.cancel();}catch(IllegalStateException exception){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,exception.getMessage());
        }
        return mapper.toResponse(orders.save(order));
    }

    @Override
    public OrderDtos.Response updateStatus(long orderId, OrderStatus status){
        FoodOrder order=orders.findById(orderId).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND,"Order not found"));
        try{order.transition(status);}catch(IllegalStateException exception){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,exception.getMessage());
        }
        return mapper.toResponse(orders.save(order));
    }
}

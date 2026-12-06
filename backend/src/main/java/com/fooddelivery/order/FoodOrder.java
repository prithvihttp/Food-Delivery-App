package com.fooddelivery.order;

import com.fooddelivery.auth.User;
import com.fooddelivery.customer.Address;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

@Entity
@Table(name = "orders")
public class FoodOrder {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name="order_number", nullable=false, unique=true)
    private String orderNumber;
    @ManyToOne(optional=false) @JoinColumn(name="customer_id")
    private User customer;
    @ManyToOne(optional=false) @JoinColumn(name="address_id")
    private Address address;
    @Enumerated(EnumType.STRING) @Column(nullable=false)
    private OrderStatus status;
    @Enumerated(EnumType.STRING) @Column(name="payment_method", nullable=false)
    private PaymentMethod paymentMethod;
    @Enumerated(EnumType.STRING) @Column(name="payment_status", nullable=false)
    private PaymentStatus paymentStatus;
    @Column(nullable=false) private BigDecimal subtotal;
    @Column(nullable=false) private BigDecimal discount;
    @Column(name="delivery_charge", nullable=false) private BigDecimal deliveryCharge;
    @Column(nullable=false) private BigDecimal tax;
    @Column(nullable=false) private BigDecimal total;
    @Column(name="coupon_code") private String couponCode;
    @Column(name="idempotency_key", nullable=false, unique=true)
    private String idempotencyKey;
    @Column(name="created_at", nullable=false) private Instant createdAt;
    @Column(name="updated_at", nullable=false) private Instant updatedAt;
    @OneToMany(mappedBy="order", cascade=CascadeType.ALL, orphanRemoval=true)
    private final Set<OrderItem> items=new LinkedHashSet<>();

    protected FoodOrder() {}
    public FoodOrder(User customer, Address address, PaymentMethod paymentMethod,
                     String idempotencyKey, BigDecimal subtotal, BigDecimal discount,
                     BigDecimal deliveryCharge, BigDecimal tax, BigDecimal total, String couponCode) {
        this.customer=customer; this.address=address; this.paymentMethod=paymentMethod;
        this.idempotencyKey=idempotencyKey; this.subtotal=subtotal; this.discount=discount;
        this.deliveryCharge=deliveryCharge; this.tax=tax; this.total=total; this.couponCode=couponCode;
        this.status=OrderStatus.PLACED;
        this.paymentStatus=paymentMethod==PaymentMethod.COD ? PaymentStatus.PENDING : PaymentStatus.PENDING;
        this.orderNumber="FD-"+UUID.randomUUID().toString().substring(0,8).toUpperCase();
    }
    @PrePersist void onCreate(){createdAt=Instant.now();updatedAt=createdAt;}
    @PreUpdate void onUpdate(){updatedAt=Instant.now();}

    public Long getId(){return id;}
    public String getOrderNumber(){return orderNumber;}
    public User getCustomer(){return customer;}
    public OrderStatus getStatus(){return status;}
    public PaymentStatus getPaymentStatus(){return paymentStatus;}
    public BigDecimal getSubtotal(){return subtotal;}
    public BigDecimal getDiscount(){return discount;}
    public BigDecimal getDeliveryCharge(){return deliveryCharge;}
    public BigDecimal getTax(){return tax;}
    public Address getAddress(){return address;}
    public BigDecimal getTotal(){return total;}
    public PaymentMethod getPaymentMethod(){return paymentMethod;}
    public String getCouponCode(){return couponCode;}
    public Set<OrderItem> getItems(){return items;}
    public Instant getCreatedAt(){return createdAt;}
    public void confirm(){transition(OrderStatus.CONFIRMED);}
    public void cancel(){if(status==OrderStatus.DELIVERED||status==OrderStatus.CANCELLED) throw new IllegalStateException("Order cannot be cancelled"); status=OrderStatus.CANCELLED;}
    public void transition(OrderStatus next){
        Map<OrderStatus, Set<OrderStatus>> allowed=Map.of(
            OrderStatus.PLACED, Set.of(OrderStatus.CONFIRMED, OrderStatus.CANCELLED),
            OrderStatus.CONFIRMED, Set.of(OrderStatus.PREPARING, OrderStatus.ASSIGNED, OrderStatus.CANCELLED),
            OrderStatus.PREPARING, Set.of(OrderStatus.READY_FOR_PICKUP, OrderStatus.CANCELLED),
            OrderStatus.READY_FOR_PICKUP, Set.of(OrderStatus.ASSIGNED),
            OrderStatus.ASSIGNED, Set.of(OrderStatus.ACCEPTED, OrderStatus.CANCELLED),
            OrderStatus.ACCEPTED, Set.of(OrderStatus.PICKED_UP),
            OrderStatus.PICKED_UP, Set.of(OrderStatus.OUT_FOR_DELIVERY),
            OrderStatus.OUT_FOR_DELIVERY, Set.of(OrderStatus.DELIVERED));
        if(!allowed.getOrDefault(status, Set.of()).contains(next)) throw new IllegalStateException("Invalid order status transition");
        status=next;
    }
}

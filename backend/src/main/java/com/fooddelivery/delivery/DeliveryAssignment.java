package com.fooddelivery.delivery;

import com.fooddelivery.auth.User;
import com.fooddelivery.order.FoodOrder;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "delivery_assignments")
public class DeliveryAssignment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @OneToOne(optional=false) @JoinColumn(name="order_id",nullable=false,unique=true)
    private FoodOrder order;
    @ManyToOne @JoinColumn(name="partner_id")
    private User partner;
    @Enumerated(EnumType.STRING) @Column(nullable=false)
    private DeliveryStatus status;
    @Column(name="assigned_at") private Instant assignedAt;
    @Column(name="completed_at") private Instant completedAt;

    protected DeliveryAssignment(){}
    public DeliveryAssignment(FoodOrder order, User partner) {
        this.order=order; this.partner=partner; this.status=DeliveryStatus.ASSIGNED;
        this.assignedAt=Instant.now();
    }
    public Long getId(){return id;}
    public FoodOrder getOrder(){return order;}
    public User getPartner(){return partner;}
    public DeliveryStatus getStatus(){return status;}
    public void accept(){if(status!=DeliveryStatus.ASSIGNED) throw new IllegalStateException("Assignment is not available"); status=DeliveryStatus.ACCEPTED; order.transition(com.fooddelivery.order.OrderStatus.ACCEPTED);}
    public void reject(){if(status!=DeliveryStatus.ASSIGNED) throw new IllegalStateException("Assignment is not available"); status=DeliveryStatus.REJECTED;}
    public void updateStatus(DeliveryStatus next){
        if(next==DeliveryStatus.PICKED_UP && status==DeliveryStatus.ACCEPTED){status=next;order.transition(com.fooddelivery.order.OrderStatus.PICKED_UP);}
        else if(next==DeliveryStatus.OUT_FOR_DELIVERY && status==DeliveryStatus.PICKED_UP){status=next;order.transition(com.fooddelivery.order.OrderStatus.OUT_FOR_DELIVERY);}
        else if(next==DeliveryStatus.DELIVERED && status==DeliveryStatus.OUT_FOR_DELIVERY){status=next;order.transition(com.fooddelivery.order.OrderStatus.DELIVERED);completedAt=Instant.now();}
        else throw new IllegalStateException("Invalid delivery status transition");
    }
}

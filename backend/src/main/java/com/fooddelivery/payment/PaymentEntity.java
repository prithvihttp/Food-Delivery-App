package com.fooddelivery.payment;

import com.fooddelivery.order.FoodOrder;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name="payments")
public class PaymentEntity {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @OneToOne(optional=false) @JoinColumn(name="order_id",nullable=false,unique=true) private FoodOrder order;
    @Column(nullable=false) private String provider;
    @Column(name="provider_payment_id") private String providerPaymentId;
    @Column(nullable=false) private String status;
    @Column(nullable=false) private BigDecimal amount;
    @Column(name="signature_verified",nullable=false) private boolean signatureVerified;
    @Column(name="created_at",nullable=false) private Instant createdAt;

    protected PaymentEntity(){}
    public PaymentEntity(FoodOrder order,String provider,BigDecimal amount,String status){
        this.order=order;this.provider=provider;this.amount=amount;this.status=status;
    }
    @PrePersist void onCreate(){createdAt=Instant.now();}
    public Long getId(){return id;}
    public FoodOrder getOrder(){return order;}
    public String getProvider(){return provider;}
    public BigDecimal getAmount(){return amount;}
    public String getStatus(){return status;}
    public void verify(String providerPaymentId){this.providerPaymentId=providerPaymentId;this.signatureVerified=true;this.status="PAID";}
    public void fail(){status="FAILED";}
}

package com.fooddelivery.customer;

import com.fooddelivery.auth.User;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "addresses")
public class Address {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    @Column(nullable=false) private String label;
    @Column(nullable=false) private String line1;
    private String line2;
    @Column(nullable=false) private String city;
    @Column(nullable=false) private String state;
    @Column(name="postal_code", nullable=false) private String postalCode;
    private BigDecimal latitude;
    private BigDecimal longitude;
    @Column(name="is_default", nullable=false) private boolean defaultAddress;

    protected Address() {}
    public Address(User user, String label, String line1, String line2, String city,
                   String state, String postalCode, BigDecimal latitude, BigDecimal longitude,
                   boolean defaultAddress) {
        this.user=user; this.label=label; this.line1=line1; this.line2=line2;
        this.city=city; this.state=state; this.postalCode=postalCode;
        this.latitude=latitude; this.longitude=longitude; this.defaultAddress=defaultAddress;
    }
    public Long getId(){return id;}
    public User getUser(){return user;}
    public boolean isDefaultAddress(){return defaultAddress;}
    public String getLabel(){return label;}
    public String getLine1(){return line1;}
    public String getLine2(){return line2;}
    public String getCity(){return city;}
    public String getState(){return state;}
    public String getPostalCode(){return postalCode;}
    public BigDecimal getLatitude(){return latitude;}
    public BigDecimal getLongitude(){return longitude;}
}

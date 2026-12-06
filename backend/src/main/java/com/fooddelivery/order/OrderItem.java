package com.fooddelivery.order;

import com.fooddelivery.food.Food;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name="order_items")
public class OrderItem {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false) @JoinColumn(name="order_id") private FoodOrder order;
    @ManyToOne @JoinColumn(name="food_id") private Food food;
    @Column(name="item_name", nullable=false) private String itemName;
    @Column(name="unit_price", nullable=false) private BigDecimal unitPrice;
    @Column(nullable=false) private Integer quantity;
    @Column(name="line_total", nullable=false) private BigDecimal lineTotal;

    protected OrderItem(){}
    public OrderItem(FoodOrder order, Food food){
        this.order=order; this.food=food; this.itemName=food.getName();
        this.unitPrice=food.getPrice();
    }
    public void setQuantity(int quantity){this.quantity=quantity;this.lineTotal=unitPrice.multiply(BigDecimal.valueOf(quantity));}
    public String getItemName(){return itemName;}
    public BigDecimal getUnitPrice(){return unitPrice;}
    public Integer getQuantity(){return quantity;}
    public BigDecimal getLineTotal(){return lineTotal;}
}

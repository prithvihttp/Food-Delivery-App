package com.fooddelivery.cart;

import com.fooddelivery.food.Food;
import jakarta.persistence.*;

@Entity
@Table(name = "cart_items", uniqueConstraints = @UniqueConstraint(columnNames = {"cart_id", "food_id"}))
public class CartItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false)
    @JoinColumn(name = "cart_id", nullable = false)
    private Cart cart;
    @ManyToOne(optional = false)
    @JoinColumn(name = "food_id", nullable = false)
    private Food food;
    @Column(nullable = false)
    private Integer quantity;

    protected CartItem() {}
    public CartItem(Cart cart, Food food, int quantity) {
        this.cart = cart;
        this.food = food;
        this.quantity = quantity;
    }
    public Long getId() { return id; }
    public Food getFood() { return food; }
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
}

package com.fooddelivery.food;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "foods")
public class Food {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false) private String name;
    @Column(nullable = false, length = 1000) private String description;
    @Column(nullable = false, precision = 10, scale = 2) private BigDecimal price;
    @Column(nullable = false) private BigDecimal rating;
    @Column(name = "prep_minutes", nullable = false) private Integer prepMinutes;
    @Column(name = "image_url", nullable = false) private String imageUrl;
    @Column(name = "is_vegetarian", nullable = false) private boolean vegetarian;
    @Column(nullable = false) private boolean available;
    @Column(name = "category_id", nullable = false) private Long categoryId;

    protected Food() {}

    public Food(String name, String description, BigDecimal price, BigDecimal rating,
                Integer prepMinutes, String imageUrl, boolean vegetarian,
                boolean available, Long categoryId) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.rating = rating;
        this.prepMinutes = prepMinutes;
        this.imageUrl = imageUrl;
        this.vegetarian = vegetarian;
        this.available = available;
        this.categoryId = categoryId;
    }

    public void update(String name, String description, BigDecimal price, BigDecimal rating,
                       Integer prepMinutes, String imageUrl, boolean vegetarian,
                       boolean available, Long categoryId) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.rating = rating;
        this.prepMinutes = prepMinutes;
        this.imageUrl = imageUrl;
        this.vegetarian = vegetarian;
        this.available = available;
        this.categoryId = categoryId;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public BigDecimal getPrice() { return price; }
    public BigDecimal getRating() { return rating; }
    public Integer getPrepMinutes() { return prepMinutes; }
    public String getImageUrl() { return imageUrl; }
    public boolean isVegetarian() { return vegetarian; }
    public boolean isAvailable() { return available; }
    public Long getCategoryId() { return categoryId; }
}

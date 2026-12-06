package com.fooddelivery.food;

import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
@RestController
@RequestMapping("/api/v1/foods")
public class FoodController {
    private final FoodRepository foods;

    public FoodController(FoodRepository foods) { this.foods = foods; }

    @GetMapping
    public Page<FoodResponse> list(@RequestParam(defaultValue = "") String search,
                                   @RequestParam(defaultValue = "0") int page,
                                   @RequestParam(defaultValue = "12") int size) {
        Pageable pageable = PageRequest.of(Math.max(0, page), Math.min(Math.max(1, size), 50),
                Sort.by(Sort.Direction.DESC, "rating"));
        return (search.isBlank() ? foods.findByAvailableTrue(pageable)
                : foods.findByAvailableTrueAndNameContainingIgnoreCase(search.trim(), pageable))
                .map(FoodResponse::from);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable Long id) {
        return foods.findById(id).map(food -> ResponseEntity.ok(FoodResponse.from(food)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    public record FoodResponse(Long id, String name, String description, BigDecimal price,
                               BigDecimal rating, Integer prepMinutes, String imageUrl,
                               boolean vegetarian) {
        static FoodResponse from(Food food) {
            return new FoodResponse(food.getId(), food.getName(), food.getDescription(), food.getPrice(),
                    food.getRating(), food.getPrepMinutes(), food.getImageUrl(), food.isVegetarian());
        }
    }
}

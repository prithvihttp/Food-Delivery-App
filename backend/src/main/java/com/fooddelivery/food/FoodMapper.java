package com.fooddelivery.food;

import org.springframework.stereotype.Component;

@Component
public class FoodMapper {
    public FoodDtos.Response toResponse(Food food) {
        return new FoodDtos.Response(food.getId(), food.getName(), food.getDescription(),
                food.getPrice(), food.getRating(), food.getPrepMinutes(),
                food.getImageUrl(), food.isVegetarian(), food.isAvailable(),
                food.getCategoryId());
    }

    public Food fromRequest(FoodDtos.Request request) {
        return new Food(request.name(), request.description(), request.price(), request.rating(),
                request.prepMinutes(), request.imageUrl(), request.vegetarian(),
                request.available(), request.categoryId());
    }
}

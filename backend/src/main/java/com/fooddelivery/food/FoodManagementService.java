package com.fooddelivery.food;

public interface FoodManagementService {
    FoodDtos.Response create(FoodDtos.Request request);
    FoodDtos.Response update(long id, FoodDtos.Request request);
    void delete(long id);
}

package com.fooddelivery.food;

import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class FoodManagementServiceImpl implements FoodManagementService {
    private final FoodRepository foods;
    private final FoodMapper mapper;

    public FoodManagementServiceImpl(FoodRepository foods, FoodMapper mapper) {
        this.foods = foods;
        this.mapper = mapper;
    }

    @Override
    public FoodDtos.Response create(FoodDtos.Request request) {
        Food food = mapper.fromRequest(request);
        return mapper.toResponse(foods.save(food));
    }

    @Override
    public FoodDtos.Response update(long id, FoodDtos.Request request) {
        Food food = foods.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Food not found"));
        food.update(request.name(), request.description(), request.price(), request.rating(),
                request.prepMinutes(), request.imageUrl(), request.vegetarian(),
                request.available(), request.categoryId());
        return mapper.toResponse(foods.save(food));
    }

    @Override
    public void delete(long id) {
        if (!foods.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Food not found");
        }
        foods.deleteById(id);
    }
}

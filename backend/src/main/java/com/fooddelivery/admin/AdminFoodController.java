package com.fooddelivery.admin;

import com.fooddelivery.food.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/foods")
@PreAuthorize("hasRole('ADMIN')")
public class AdminFoodController {
    private final FoodManagementService foods;

    public AdminFoodController(FoodManagementService foods) {
        this.foods = foods;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FoodDtos.Response create(@Valid @RequestBody FoodDtos.Request request) {
        return foods.create(request);
    }

    @PutMapping("/{id}")
    public FoodDtos.Response update(@PathVariable long id,
                                    @Valid @RequestBody FoodDtos.Request request) {
        return foods.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        foods.delete(id);
    }
}

package com.fooddelivery.food;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public final class FoodDtos {
    private FoodDtos() {}

    public record Request(@NotBlank @Size(max = 180) String name,
                          @NotBlank @Size(max = 1000) String description,
                          @NotNull @DecimalMin("0.01") @Digits(integer = 8, fraction = 2) BigDecimal price,
                          @NotNull @DecimalMin("0.0") @DecimalMax("5.0") BigDecimal rating,
                          @Min(1) @Max(180) int prepMinutes,
                          @NotBlank @Size(max = 1000) String imageUrl,
                          boolean vegetarian,
                          boolean available,
                          @Positive long categoryId) {}

    public record Response(long id, String name, String description, BigDecimal price,
                           BigDecimal rating, int prepMinutes, String imageUrl,
                           boolean vegetarian, boolean available, long categoryId) {}
}

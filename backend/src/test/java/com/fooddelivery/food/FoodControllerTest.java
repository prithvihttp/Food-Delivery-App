package com.fooddelivery.food;

import com.fooddelivery.auth.UserRepository;
import com.fooddelivery.security.JwtService;
import com.fooddelivery.security.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(FoodController.class)
@Import(SecurityConfig.class)
class FoodControllerTest {
    @Autowired MockMvc mockMvc;
    @MockBean FoodRepository foods;
    @MockBean JwtService jwtService;
    @MockBean UserRepository users;

    @Test
    void listsAvailableFoodsWithStableResponseShape() throws Exception {
        Food food = new Food();
        when(foods.findByAvailableTrue(any())).thenReturn(new PageImpl<>(List.of(food)));

        mockMvc.perform(get("/api/v1/foods"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());
    }

    @Test
    void returnsNotFoundForUnknownFood() throws Exception {
        when(foods.findById(99L)).thenReturn(java.util.Optional.empty());

        mockMvc.perform(get("/api/v1/foods/99"))
                .andExpect(status().isNotFound());
    }
}

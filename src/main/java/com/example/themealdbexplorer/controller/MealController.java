package com.example.themealdbexplorer.controller;

import com.example.themealdbexplorer.dto.CategoryDto;
import com.example.themealdbexplorer.dto.MealDto;
import com.example.themealdbexplorer.service.MealService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*") // allow calls from your React frontend
public class MealController {

    private final MealService mealService;

    public MealController(MealService mealService) {
        this.mealService = mealService;
    }

    // GET all categories
    @GetMapping("/categories")
    public ResponseEntity<List<CategoryDto>> getCategories() {
        return ResponseEntity.ok(mealService.getCategories());
    }

    // Search meals by name
    @GetMapping("/meals/search")
    public ResponseEntity<List<MealDto>> searchMeals(@RequestParam("query") String query) {
        return ResponseEntity.ok(mealService.searchMeals(query));
    }

    // Filter meals by category
    @GetMapping("/meals/category/{category}")
    public ResponseEntity<List<MealDto>> getMealsByCategory(@PathVariable String category) {
        return ResponseEntity.ok(mealService.getMealsByCategory(category));
    }

    // Get meal details by ID
    @GetMapping("/meals/{id}")
    public ResponseEntity<MealDto> getMealById(@PathVariable String id) {
        return ResponseEntity.ok(mealService.getMealById(id));
    }

    // Get random meal
    @GetMapping("/meals/random")
    public ResponseEntity<MealDto> getRandomMeal() {
        return ResponseEntity.ok(mealService.getRandomMeal());
    }
}

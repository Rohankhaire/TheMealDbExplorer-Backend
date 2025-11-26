package com.example.themealdbexplorer.service;

import com.example.themealdbexplorer.dto.CategoryDto;
import com.example.themealdbexplorer.dto.CategoryResponse;
import com.example.themealdbexplorer.dto.MealDto;
import com.example.themealdbexplorer.dto.MealResponse;
import com.example.themealdbexplorer.exception.ApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;
import java.util.List;

@Service
public class MealService {

    private final RestTemplate restTemplate;
    private final CacheService cacheService;
    private final String baseUrl;

    public MealService(RestTemplate restTemplate,
                       CacheService cacheService,
                       @Value("${themealdb.base-url}") String baseUrl) {
        this.restTemplate = restTemplate;
        this.cacheService = cacheService;
        this.baseUrl = baseUrl;
    }

    public List<CategoryDto> getCategories() {
        String cacheKey = "categories";
        List<CategoryDto> cached = cacheService.get(cacheKey, List.class);
        if (cached != null) {
            return cached;
        }

        String url = baseUrl + "/categories.php";
        try {
            CategoryResponse response = restTemplate.getForObject(url, CategoryResponse.class);
            if (response == null || response.getCategories() == null) {
                throw new ApiException("No categories found", HttpStatus.NOT_FOUND.value());
            }
            List<CategoryDto> categories = response.getCategories();
            cacheService.put(cacheKey, categories);
            return categories;
        } catch (RestClientException e) {
            throw new ApiException("Failed to fetch categories: " + e.getMessage(),
                    HttpStatus.BAD_GATEWAY.value());
        }
    }

    public List<MealDto> searchMeals(String query) {
        if (query == null || query.isBlank()) {
            return Collections.emptyList();
        }
        String cacheKey = "search:" + query.trim().toLowerCase();
        List<MealDto> cached = cacheService.get(cacheKey, List.class);
        if (cached != null) {
            return cached;
        }

        String url = baseUrl + "/search.php?s=" + query.trim();
        try {
            MealResponse response = restTemplate.getForObject(url, MealResponse.class);
            if (response == null || response.getMeals() == null) {
                return Collections.emptyList();
            }
            List<MealDto> meals = response.getMeals();
            cacheService.put(cacheKey, meals);
            return meals;
        } catch (RestClientException e) {
            throw new ApiException("Failed to search meals: " + e.getMessage(),
                    HttpStatus.BAD_GATEWAY.value());
        }
    }

    public List<MealDto> getMealsByCategory(String category) {
        if (category == null || category.isBlank()) {
            return Collections.emptyList();
        }
        String cacheKey = "category:" + category.trim().toLowerCase();
        List<MealDto> cached = cacheService.get(cacheKey, List.class);
        if (cached != null) {
            return cached;
        }

        String url = baseUrl + "/filter.php?c=" + category.trim();
        try {
            MealResponse response = restTemplate.getForObject(url, MealResponse.class);
            if (response == null || response.getMeals() == null) {
                return Collections.emptyList();
            }
            List<MealDto> meals = response.getMeals();
            cacheService.put(cacheKey, meals);
            return meals;
        } catch (RestClientException e) {
            throw new ApiException("Failed to fetch meals by category: " + e.getMessage(),
                    HttpStatus.BAD_GATEWAY.value());
        }
    }

    public MealDto getMealById(String id) {
        if (id == null || id.isBlank()) {
            throw new ApiException("Meal id is required", HttpStatus.BAD_REQUEST.value());
        }
        String cacheKey = "meal:" + id;
        MealDto cached = cacheService.get(cacheKey, MealDto.class);
        if (cached != null) {
            return cached;
        }

        String url = baseUrl + "/lookup.php?i=" + id;
        try {
            MealResponse response = restTemplate.getForObject(url, MealResponse.class);
            if (response == null || response.getMeals() == null || response.getMeals().isEmpty()) {
                throw new ApiException("Meal not found for id: " + id, HttpStatus.NOT_FOUND.value());
            }
            MealDto meal = response.getMeals().get(0);
            cacheService.put(cacheKey, meal);
            return meal;
        } catch (RestClientException e) {
            throw new ApiException("Failed to fetch meal by id: " + e.getMessage(),
                    HttpStatus.BAD_GATEWAY.value());
        }
    }

    public MealDto getRandomMeal() {
        String cacheKey = "randomMeal";
        MealDto cached = cacheService.get(cacheKey, MealDto.class);
        if (cached != null) {
            return cached;
        }

        String url = baseUrl + "/random.php";
        try {
            MealResponse response = restTemplate.getForObject(url, MealResponse.class);
            if (response == null || response.getMeals() == null || response.getMeals().isEmpty()) {
                throw new ApiException("No random meal returned", HttpStatus.NOT_FOUND.value());
            }
            MealDto meal = response.getMeals().get(0);
            cacheService.put(cacheKey, meal);
            return meal;
        } catch (RestClientException e) {
            throw new ApiException("Failed to fetch random meal: " + e.getMessage(),
                    HttpStatus.BAD_GATEWAY.value());
        }
    }
}

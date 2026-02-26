package com.securin.recipe.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.securin.recipe.dto.RecipeCreateRequest;
import com.securin.recipe.dto.Recipedto;
import com.securin.recipe.entity.Recipe;
import com.securin.recipe.repository.RecipeRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.io.File;
import java.util.List;
import java.util.Map;

@Service
public class RecipeService {
    private final RecipeRepository reciperepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public RecipeService(RecipeRepository reciperepository) {
        this.reciperepository = reciperepository;
    }

    @PostConstruct
    public void loadOnStartup() throws Exception {
        if (reciperepository.count() == 0) {
            loadFromJson();
        }
    }

    private String parseString(Object value) {
        if (value == null) {
            return null;
        }
        String text = value.toString().trim();
        return text.isEmpty() || "null".equalsIgnoreCase(text) ? null : text;
    }

    public Recipe createRecipe(RecipeCreateRequest request) {
        validateCreateRequest(request);

        Recipe recipe = new Recipe();
        recipe.setId(nextRecipeId());
        recipe.setTitle(request.getTitle().trim());
        recipe.setCuisine(request.getCuisine().trim());
        recipe.setRating(request.getRating() == null ? 0.0f : request.getRating());
        recipe.setPrep_time(request.getPrep_time());
        recipe.setCook_time(request.getCook_time());
        recipe.setTotal_time(request.getPrep_time() + request.getCook_time());
        recipe.setDescription(parseString(request.getDescription()));
        recipe.setServes(parseString(request.getServes()));
        recipe.setNutrients(request.getNutrients());

        return reciperepository.save(recipe);
    }

    public List<Recipe> getTopRecipes(Integer limit) {
        int safeLimit = (limit == null || limit < 1) ? 5 : limit;
        return reciperepository.findByRatingIsNotNullOrderByRatingDesc(PageRequest.of(0, safeLimit));
    }

    private int loadFromJson() throws Exception {
        File file = new ClassPathResource("US_recipes_null.json").getFile();
        Map<String, Recipedto> data = objectMapper.readValue(file, new TypeReference<Map<String, Recipedto>>() {});
        int inserted = 0;
        int currentId = reciperepository.findTopByOrderByIdDesc()
                .map(Recipe::getId)
                .orElse(0);

        for (Recipedto dto : data.values()) {
            Recipe recipe = new Recipe();
            recipe.setId(++currentId);
            recipe.setCuisine(dto.getCuisine());
            recipe.setTitle(dto.getTitle());
            recipe.setRating(parseFloatSafe(dto.getRating()));
            recipe.setPrep_time(parseIntSafe(dto.getPrep_time()));
            recipe.setCook_time(parseIntSafe(dto.getCook_time()));
            recipe.setTotal_time(parseIntSafe(dto.getTotal_time()));
            recipe.setDescription(dto.getDescription());
            recipe.setNutrients(dto.getNutrients());
            recipe.setServes(parseString(dto.getServes()));
            reciperepository.save(recipe);
            inserted++;
        }

        return inserted;
    }

    private int nextRecipeId() {
        return reciperepository.findTopByOrderByIdDesc()
                .map(Recipe::getId)
                .map(id -> id + 1)
                .orElse(1);
    }

    private Float parseFloatSafe(Object value) {
        if (value == null) {
            return null;
        }
        String text = value.toString().trim();
        if (text.isEmpty() || "null".equalsIgnoreCase(text)) {
            return null;
        }
        return Float.parseFloat(text);
    }

    private Integer parseIntSafe(Object value) {
        if (value == null) {
            return null;
        }
        String text = value.toString().trim();
        if (text.isEmpty() || "null".equalsIgnoreCase(text)) {
            return null;
        }
        return Integer.parseInt(text);
    }

    private void validateCreateRequest(RecipeCreateRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Request body is required");
        }
        if (request.getTitle() == null || request.getTitle().trim().isEmpty()) {
            throw new IllegalArgumentException("title is required");
        }
        if (request.getCuisine() == null || request.getCuisine().trim().isEmpty()) {
            throw new IllegalArgumentException("cuisine is required");
        }
        if (request.getPrep_time() == null) {
            throw new IllegalArgumentException("prep_time is required");
        }
        if (request.getCook_time() == null) {
            throw new IllegalArgumentException("cook_time is required");
        }
    }
}

package com.securin.recipe.Controller;

import com.securin.recipe.dto.RecipeCreateRequest;
import com.securin.recipe.entity.Recipe;
import com.securin.recipe.service.RecipeService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping({"/recipes"})
public class RecipeController {

    private final RecipeService recipeService;

    public RecipeController(RecipeService recipeService) {
        this.recipeService = recipeService;

    }

    @PostMapping("/post")
    @ResponseStatus(HttpStatus.CREATED)
    public Recipe createRecipe(@RequestBody RecipeCreateRequest request) {
        return recipeService.createRecipe(request);
    }

    @GetMapping("/top")
    public Map<String, List<Recipe>> getTopRecipes(@RequestParam(defaultValue = "5") Integer limit) {
        return Map.of("data", recipeService.getTopRecipes(limit));
    }
}

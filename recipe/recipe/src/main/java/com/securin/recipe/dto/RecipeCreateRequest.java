package com.securin.recipe.dto;

import lombok.Data;

import java.util.Map;

@Data
public class RecipeCreateRequest {
    private String title;
    private String cuisine;
    private Float rating;
    private Integer prep_time;
    private Integer cook_time;
    private String description;
    private Map<String, Object> nutrients;
    private String serves;
}

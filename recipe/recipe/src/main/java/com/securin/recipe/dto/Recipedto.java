package com.securin.recipe.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.Column;
import lombok.Data;

import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class Recipedto {
    private String title;
    private String cuisine;
    private Object rating;
    private Object prep_time;
    private Object cook_time;
    private Object total_time;

    @Column(columnDefinition = "LONGTEXT")
    private String description;

    @Column(columnDefinition = "LONGTEXT")
    private Map<String,Object> nutrients;
    private Object serves;


}

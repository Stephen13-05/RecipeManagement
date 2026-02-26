package com.securin.recipe.repository;

import com.securin.recipe.entity.Recipe;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RecipeRepository extends JpaRepository<Recipe, Integer>{
    List<Recipe> findByRatingIsNotNullOrderByRatingDesc(Pageable pageable);
    Optional<Recipe> findTopByOrderByIdDesc();
}

package com.example.grsapp6

import com.example.grsapp6.InMemoryRecipeRepository
import com.example.grsapp6.RecipeRepository


object ServiceLocator {
    var recipeRepository: RecipeRepository = InMemoryRecipeRepository()
        internal set
}
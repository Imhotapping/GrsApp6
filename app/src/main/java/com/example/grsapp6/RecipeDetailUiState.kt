package com.example.grsapp6

import com.example.grsapp6.Recipe

sealed interface RecipeDetailUiState {
    data object Loading : RecipeDetailUiState
    data object NotFound : RecipeDetailUiState
    data class Content(val recipe: Recipe) : RecipeDetailUiState
}
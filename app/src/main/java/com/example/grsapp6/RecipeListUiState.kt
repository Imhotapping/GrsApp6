package com.example.grsapp6

import com.example.grsapp6.Recipe

sealed interface RecipeListUiState {
    data object Loading : RecipeListUiState
    data object Empty : RecipeListUiState
    data class Content(val recipes: List<Recipe>) : RecipeListUiState
}
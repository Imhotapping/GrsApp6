package com.example.grsapp6

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class RecipeViewModel : ViewModel() {

    private val _recipes = MutableStateFlow(RecipeRepository.getInitialRecipes())
    val recipes: StateFlow<List<Recipe>> = _recipes.asStateFlow()

    fun toggleLike(id: String) {
        _recipes.update { list ->
            list.map { if (it.id == id) it.toggleLike() else it }
        }
    }

    fun addRecipe() {
        _recipes.update { it + RecipeRepository.randomRecipe() }
    }
}
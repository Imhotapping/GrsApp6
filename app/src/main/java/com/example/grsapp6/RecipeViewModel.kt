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

    fun moveItem(from: Int, to: Int) {
        _recipes.update { list ->
            if (from !in list.indices || to !in list.indices) return@update list
            list.toMutableList().apply {
                val item = removeAt(from)
                add(to, item)
            }
        }
    }

    fun removeRecipe(id: String): Pair<Recipe, Int>? {
        val list = _recipes.value
        val index = list.indexOfFirst { it.id == id }
        if (index == -1) return null
        val removed = list[index]
        _recipes.update { current -> current.filterNot { it.id == id } }
        return removed to index
    }

    fun restoreRecipe(recipe: Recipe, position: Int) {
        _recipes.update { list ->
            if (list.any { it.id == recipe.id }) return@update list
            list.toMutableList().apply {
                add(position.coerceIn(0, size), recipe)
            }
        }
    }
}


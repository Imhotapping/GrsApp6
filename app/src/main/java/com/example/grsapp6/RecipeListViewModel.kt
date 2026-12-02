package com.example.grsapp6

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.grsapp6.R
import com.example.grsapp6.Recipe
import com.example.grsapp6.ServiceLocator
import com.example.grsapp6.RecipeRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn

class RecipeListViewModel : ViewModel() {

    private val repository: RecipeRepository = ServiceLocator.recipeRepository

    val uiState: StateFlow<RecipeListUiState> = repository.recipes
        .map { list ->
            when {
                list == null -> RecipeListUiState.Loading
                list.isEmpty() -> RecipeListUiState.Empty
                else -> RecipeListUiState.Content(list)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = RecipeListUiState.Loading
        )

    private val _events = Channel<RecipeUiEvent>(Channel.BUFFERED)
    val events: Flow<RecipeUiEvent> = _events.receiveAsFlow()

    fun onLikeClick(recipe: Recipe) {
        repository.toggleLike(recipe.id)
        val msgRes = if (recipe.isLiked) R.string.recipe_unliked else R.string.recipe_liked
        _events.trySend(RecipeUiEvent.ShowToast(msgRes, recipe.title))
    }

    fun onRecipeClick(recipe: Recipe) {
        _events.trySend(RecipeUiEvent.NavigateToDetail(recipe.id))
    }

    fun onAddClick() {
        repository.addRecipe()
    }

    fun onMove(from: Int, to: Int) {
        repository.moveItem(from, to)
    }

    fun onSwipeDelete(recipe: Recipe) {
        val removed = repository.removeRecipe(recipe.id) ?: return
        _events.trySend(RecipeUiEvent.ShowUndoSnackbar(removed.first, removed.second))
    }

    fun onUndoDelete(recipe: Recipe, position: Int) {
        repository.restoreRecipe(recipe, position)
    }
}
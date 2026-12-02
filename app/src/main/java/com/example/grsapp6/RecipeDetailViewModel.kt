package com.example.grsapp6

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.grsapp6.R
import com.example.grsapp6.Recipe
import com.example.grsapp6.ServiceLocator
import com.example.grsapp6.RecipeRepository
import com.example.grsapp6.RecipeUiEvent
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn

class RecipeDetailViewModel(
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val repository: RecipeRepository = ServiceLocator.recipeRepository

    private val recipeId: String = checkNotNull(
        savedStateHandle[RecipeDetailFragment.ARG_RECIPE_ID]
    )

    val uiState: StateFlow<RecipeDetailUiState> = repository.recipes
        .map { list ->
            when {
                list == null -> RecipeDetailUiState.Loading
                else -> list.find { it.id == recipeId }
                    ?.let { RecipeDetailUiState.Content(it) }
                    ?: RecipeDetailUiState.NotFound
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = RecipeDetailUiState.Loading
        )

    private val _events = Channel<RecipeUiEvent>(Channel.BUFFERED)
    val events: Flow<RecipeUiEvent> = _events.receiveAsFlow()

    fun onLikeClick() {
        val recipe = (uiState.value as? RecipeDetailUiState.Content)?.recipe ?: return
        repository.toggleLike(recipe.id)
        val msgRes = if (recipe.isLiked) R.string.recipe_unliked else R.string.recipe_liked
        _events.trySend(RecipeUiEvent.ShowToast(msgRes, recipe.title))
    }
}
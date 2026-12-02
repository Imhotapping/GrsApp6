package com.example.grsapp6

import androidx.annotation.StringRes
import com.example.grsapp6.Recipe

sealed interface RecipeUiEvent {
    data class ShowToast(
        @StringRes val messageRes: Int,
        val formatArg: String
    ) : RecipeUiEvent

    data class ShowUndoSnackbar(
        val recipe: Recipe,
        val position: Int
    ) : RecipeUiEvent

    data class NavigateToDetail(
        val recipeId: String
    ) : RecipeUiEvent
}
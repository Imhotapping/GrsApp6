package com.example.grsapp6

sealed class Recipe {

    abstract val id: String
    abstract val title: String
    abstract val imageResId: Int
    abstract val isLiked: Boolean
    abstract val description: String

    fun toggleLike(): Recipe = when (this) {
        is PastaRecipe -> copy(isLiked = !isLiked)
        is PizzaRecipe -> copy(isLiked = !isLiked)
    }

    data class PastaRecipe(
        override val id: String,
        override val title: String,
        override val imageResId: Int,
        override val isLiked: Boolean = false,
        val cookingTime: String,
        override val description: String = ""
    ) : Recipe()

    data class PizzaRecipe(
        override val id: String,
        override val title: String,
        override val imageResId: Int,
        override val isLiked: Boolean = false,
        val ingredientsCount: Int,
        override val description: String = ""
    ) : Recipe()
}
package com.example.grsapp6

import android.content.res.ColorStateList
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.grsapp6.R
import com.example.grsapp6.Recipe
import com.example.grsapp6.databinding.FragmentRecipeDetailBinding
import com.example.grsapp6.RecipeUiEvent
import kotlinx.coroutines.launch

class RecipeDetailFragment : Fragment() {

    companion object {
        const val ARG_RECIPE_ID = "arg_recipe_id"

        fun newInstance(recipeId: String) = RecipeDetailFragment().apply {
            arguments = bundleOf(ARG_RECIPE_ID to recipeId)
        }
    }

    private var _binding: FragmentRecipeDetailBinding? = null
    private val binding get() = _binding!!

    private val viewModel: RecipeDetailViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRecipeDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.buttonBack.setOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }
        binding.buttonLike.setOnClickListener { viewModel.onLikeClick() }

        observeUiState()
        observeEvents()
    }


    private fun observeUiState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    when (state) {
                        RecipeDetailUiState.Loading -> {
                            binding.contentGroup.isVisible = false
                        }
                        RecipeDetailUiState.NotFound -> {
                            Toast.makeText(
                                requireContext(),
                                "Рецепт больше недоступен",
                                Toast.LENGTH_SHORT
                            ).show()
                            parentFragmentManager.popBackStack()
                        }
                        is RecipeDetailUiState.Content -> {
                            binding.contentGroup.isVisible = true
                            bindRecipe(state.recipe)
                        }
                    }
                }
            }
        }
    }

    private fun observeEvents() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.events.collect { event ->
                    if (event is RecipeUiEvent.ShowToast) {
                        Toast.makeText(
                            requireContext(),
                            getString(event.messageRes, event.formatArg),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }
    }

    private fun bindRecipe(recipe: Recipe) {
        binding.imageRecipe.setImageResource(recipe.imageResId)
        binding.textTitle.text = recipe.title
        binding.textDescription.text = recipe.description.ifEmpty {
            "Описание пока не добавлено."
        }
        binding.textMeta.text = when (recipe) {
            is Recipe.PastaRecipe -> getString(
                R.string.cooking_time_format, recipe.cookingTime
            )
            is Recipe.PizzaRecipe -> getString(
                R.string.ingredients_format, recipe.ingredientsCount
            )
        }
        updateLikeButton(recipe.isLiked)
    }

    private fun updateLikeButton(isLiked: Boolean) {
        val ctx = requireContext()
        binding.buttonLike.setIconResource(
            if (isLiked) R.drawable.ic_favorite_filled else R.drawable.ic_favorite_outline
        )
        binding.buttonLike.iconTint = ColorStateList.valueOf(
            ContextCompat.getColor(ctx, if (isLiked) R.color.like_active else R.color.like_inactive)
        )
        binding.buttonLike.text = if (isLiked) "В избранном" else "В избранное"
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
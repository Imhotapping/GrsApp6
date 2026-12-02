package com.example.grsapp6

import android.content.res.ColorStateList
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.grsapp6.databinding.FragmentRecipeDetailBinding
import kotlinx.coroutines.launch

class RecipeDetailFragment : Fragment() {

    companion object {
        private const val ARG_RECIPE_ID = "arg_recipe_id"

        fun newInstance(recipeId: String) = RecipeDetailFragment().apply {
            arguments = bundleOf(ARG_RECIPE_ID to recipeId)
        }
    }

    private var _binding: FragmentRecipeDetailBinding? = null
    private val binding get() = _binding!!

    private val viewModel: RecipeViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRecipeDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val recipeId = requireArguments().getString(ARG_RECIPE_ID)

        binding.buttonBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.recipes.collect { list ->
                    val recipe = list.find { it.id == recipeId }
                    if (recipe == null) {
                        // Рецепт исчез (например, после process death у добавленного вручную)
                        parentFragmentManager.popBackStack()
                        return@collect
                    }
                    bindRecipe(recipe)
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
        binding.buttonLike.setOnClickListener {
            viewModel.toggleLike(recipe.id)
            val msgRes = if (recipe.isLiked) R.string.recipe_unliked else R.string.recipe_liked
            Toast.makeText(
                requireContext(),
                getString(msgRes, recipe.title),
                Toast.LENGTH_SHORT
            ).show()
        }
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
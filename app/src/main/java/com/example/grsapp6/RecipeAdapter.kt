package com.example.grsapp6

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageButton
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.grsapp6.databinding.ItemPastaBinding
import com.example.grsapp6.databinding.ItemPizzaBinding

class RecipeAdapter(
    private val onLikeClick: (Recipe) -> Unit,
    private val onRecipeClick: (Recipe) -> Unit
) : ListAdapter<Recipe, RecyclerView.ViewHolder>(DiffCallback) {

    companion object {
        private const val TYPE_PASTA = 0
        private const val TYPE_PIZZA = 1

        private object DiffCallback : DiffUtil.ItemCallback<Recipe>() {
            override fun areItemsTheSame(oldItem: Recipe, newItem: Recipe): Boolean =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: Recipe, newItem: Recipe): Boolean =
                oldItem == newItem
        }
    }

    override fun getItemViewType(position: Int): Int = when (getItem(position)) {
        is Recipe.PastaRecipe -> TYPE_PASTA
        is Recipe.PizzaRecipe -> TYPE_PIZZA
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            TYPE_PASTA -> PastaViewHolder(ItemPastaBinding.inflate(inflater, parent, false))
            TYPE_PIZZA -> PizzaViewHolder(ItemPizzaBinding.inflate(inflater, parent, false))
            else -> error("Unknown view type: $viewType")
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val recipe = getItem(position)
        when (holder) {
            is PastaViewHolder -> holder.bind(recipe as Recipe.PastaRecipe)
            is PizzaViewHolder -> holder.bind(recipe as Recipe.PizzaRecipe)
        }
        holder.itemView.setOnClickListener { onRecipeClick(recipe) }
    }

    inner class PastaViewHolder(
        private val b: ItemPastaBinding
    ) : RecyclerView.ViewHolder(b.root) {
        fun bind(item: Recipe.PastaRecipe) {
            b.textTitle.text = item.title
            b.textCookingTime.text = itemView.context.getString(
                R.string.cooking_time_format, item.cookingTime
            )
            b.imageRecipe.setImageResource(item.imageResId)
            bindLike(b.iconLike, item.isLiked, this)
        }
    }

    inner class PizzaViewHolder(
        private val b: ItemPizzaBinding
    ) : RecyclerView.ViewHolder(b.root) {
        fun bind(item: Recipe.PizzaRecipe) {
            b.textTitle.text = item.title
            b.textIngredients.text = itemView.context.getString(
                R.string.ingredients_format, item.ingredientsCount
            )
            b.imageRecipe.setImageResource(item.imageResId)
            bindLike(b.iconLike, item.isLiked, this)
        }
    }

    private fun bindLike(
        button: ImageButton,
        isLiked: Boolean,
        holder: RecyclerView.ViewHolder
    ) {
        val ctx = button.context
        button.setImageResource(
            if (isLiked) R.drawable.ic_favorite_filled else R.drawable.ic_favorite_outline
        )
        button.imageTintList = ColorStateList.valueOf(
            ContextCompat.getColor(ctx, if (isLiked) R.color.like_active else R.color.like_inactive)
        )
        button.setOnClickListener { view ->
            view.animate()
                .scaleX(1.3f).scaleY(1.3f).setDuration(100)
                .withEndAction {
                    view.animate().scaleX(1f).scaleY(1f).setDuration(120).start()
                }
                .start()

            val pos = holder.bindingAdapterPosition
            if (pos != RecyclerView.NO_POSITION) onLikeClick(getItem(pos))
        }
    }
}
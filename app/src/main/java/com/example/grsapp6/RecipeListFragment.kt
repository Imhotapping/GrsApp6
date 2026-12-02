package com.example.grsapp6

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.grsapp6.databinding.FragmentRecipeListBinding
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class RecipeListFragment : Fragment() {

    private var _binding: FragmentRecipeListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: RecipeViewModel by activityViewModels()
    private lateinit var adapter: RecipeAdapter

    private var itemTouchHelper: ItemTouchHelper? = null   // ★

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRecipeListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupItemTouchHelper()
        setupFab()
        observeRecipes()
    }

    private fun setupRecyclerView() {
        adapter = RecipeAdapter(
            onLikeClick = { recipe ->
                viewModel.toggleLike(recipe.id)
                val msgRes = if (recipe.isLiked) {
                    R.string.recipe_unliked
                } else {
                    R.string.recipe_liked
                }
                Toast.makeText(
                    requireContext(),
                    getString(msgRes, recipe.title),
                    Toast.LENGTH_SHORT
                ).show()
            },
            onRecipeClick = { recipe ->
                parentFragmentManager.beginTransaction()
                    .replace(R.id.fragmentContainer, RecipeDetailFragment.newInstance(recipe.id))
                    .addToBackStack(null)
                    .commit()
            }
        )
        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter
        binding.recyclerView.setHasFixedSize(true)
    }

    private fun setupItemTouchHelper() {
        val callback = object : ItemTouchHelper.SimpleCallback(
            ItemTouchHelper.UP or ItemTouchHelper.DOWN,
            ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT
        ) {

            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean {
                val from = viewHolder.bindingAdapterPosition
                val to = target.bindingAdapterPosition
                if (from == RecyclerView.NO_POSITION || to == RecyclerView.NO_POSITION) return false

                viewModel.moveItem(from, to)
                return true
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.bindingAdapterPosition
                if (position == RecyclerView.NO_POSITION) return

                val recipe = adapter.currentList.getOrNull(position) ?: return
                val (removed, index) = viewModel.removeRecipe(recipe.id) ?: return

                Snackbar.make(
                    binding.root,
                    getString(R.string.recipe_deleted, removed.title),
                    Snackbar.LENGTH_LONG
                ).setAction(R.string.undo) {
                    viewModel.restoreRecipe(removed, index)
                }.show()
            }

            override fun onSelectedChanged(viewHolder: RecyclerView.ViewHolder?, actionState: Int) {
                super.onSelectedChanged(viewHolder, actionState)
                if (actionState == ItemTouchHelper.ACTION_STATE_DRAG) {
                    viewHolder?.itemView?.apply {
                        alpha = 0.85f
                        scaleX = 1.02f
                        scaleY = 1.02f
                    }
                }
            }

            override fun clearView(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder
            ) {
                super.clearView(recyclerView, viewHolder)
                viewHolder.itemView.apply {
                    alpha = 1f
                    scaleX = 1f
                    scaleY = 1f
                }
            }

            override fun onChildDraw(
                c: Canvas,
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                dX: Float,
                dY: Float,
                actionState: Int,
                isCurrentlyActive: Boolean
            ) {
                if (actionState == ItemTouchHelper.ACTION_STATE_SWIPE) {
                    val item = viewHolder.itemView
                    val paint = Paint().apply { color = Color.parseColor("#E53935") }
                    if (dX > 0) {
                        c.drawRect(
                            item.left.toFloat(), item.top.toFloat(),
                            item.left + dX, item.bottom.toFloat(), paint
                        )
                    } else {
                        c.drawRect(
                            item.right + dX, item.top.toFloat(),
                            item.right.toFloat(), item.bottom.toFloat(), paint
                        )
                    }
                }
                super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive)
            }

            override fun isLongPressDragEnabled(): Boolean = true
            override fun isItemViewSwipeEnabled(): Boolean = true
        }

        itemTouchHelper = ItemTouchHelper(callback).also {
            it.attachToRecyclerView(binding.recyclerView)
        }
    }

    private fun setupFab() {
        binding.fabAdd.setOnClickListener {
            viewModel.addRecipe()
            binding.recyclerView.scrollToPosition(adapter.itemCount)
        }
    }

    private fun observeRecipes() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.recipes.collect { list ->
                    adapter.submitList(list) {
                        binding.emptyState.visibility =
                            if (list.isEmpty()) View.VISIBLE else View.GONE
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        itemTouchHelper?.attachToRecyclerView(null)
        itemTouchHelper = null
        binding.recyclerView.adapter = null
        _binding = null
        super.onDestroyView()
    }
}
package com.example.grsapp6

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.grsapp6.R
import com.example.grsapp6.Recipe
import com.example.grsapp6.RecipeAdapter
import com.example.grsapp6.databinding.FragmentRecipeListBinding
import com.example.grsapp6.RecipeDetailFragment
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class RecipeListFragment : Fragment() {

    private var _binding: FragmentRecipeListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: RecipeListViewModel by viewModels()
    private lateinit var adapter: RecipeAdapter
    private var itemTouchHelper: ItemTouchHelper? = null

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
        //setupToolbar()
        setupRecyclerView()
        setupItemTouchHelper()
        setupFab()
        observeUiState()
        observeEvents()
    }

    /*private fun setupToolbar() {
        binding.toolbar.title = getString(R.string.app_header)
    }*/

    private fun setupRecyclerView() {
        adapter = RecipeAdapter(
            onLikeClick = viewModel::onLikeClick,
            onRecipeClick = viewModel::onRecipeClick
        )
        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter
        binding.recyclerView.setHasFixedSize(true)
    }

    private fun setupItemTouchHelper() {
        val callback = object : ItemTouchHelper.SimpleCallback(
            ItemTouchHelper.UP or ItemTouchHelper.DOWN,       // drag — вертикально
            ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT     // swipe — в обе стороны
        ) {

            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean {
                val from = viewHolder.bindingAdapterPosition
                val to = target.bindingAdapterPosition
                if (from == RecyclerView.NO_POSITION || to == RecyclerView.NO_POSITION) {
                    return false
                }
                viewModel.onMove(from, to)
                return true
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.bindingAdapterPosition
                if (position == RecyclerView.NO_POSITION) return

                val recipe = adapter.currentList.getOrNull(position) ?: return
                viewModel.onSwipeDelete(recipe)
            }

            override fun onSelectedChanged(
                viewHolder: RecyclerView.ViewHolder?,
                actionState: Int
            ) {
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
                            item.left.toFloat(),
                            item.top.toFloat(),
                            item.left + dX,
                            item.bottom.toFloat(),
                            paint
                        )
                    } else {
                        c.drawRect(
                            item.right + dX,
                            item.top.toFloat(),
                            item.right.toFloat(),
                            item.bottom.toFloat(),
                            paint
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
        binding.fabAdd.setOnClickListener { viewModel.onAddClick() }
    }


    private fun observeUiState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    binding.progressIndicator.isVisible = state is RecipeListUiState.Loading

                    when (state) {
                        RecipeListUiState.Loading -> {
                            binding.emptyState.isVisible = false
                        }
                        RecipeListUiState.Empty -> {
                            binding.emptyState.isVisible = true
                            adapter.submitList(emptyList())
                        }
                        is RecipeListUiState.Content -> {
                            binding.emptyState.isVisible = false
                            adapter.submitList(state.recipes)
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
                    when (event) {
                        is RecipeUiEvent.ShowToast -> Toast.makeText(
                            requireContext(),
                            getString(event.messageRes, event.formatArg),
                            Toast.LENGTH_SHORT
                        ).show()

                        is RecipeUiEvent.ShowUndoSnackbar -> Snackbar.make(
                            binding.root,
                            getString(R.string.recipe_deleted, event.recipe.title),
                            Snackbar.LENGTH_LONG
                        ).setAction(R.string.undo) {
                            viewModel.onUndoDelete(event.recipe, event.position)
                        }.show()

                        is RecipeUiEvent.NavigateToDetail -> parentFragmentManager
                            .beginTransaction()
                            .replace(
                                R.id.fragmentContainer,
                                RecipeDetailFragment.newInstance(event.recipeId)
                            )
                            .addToBackStack(null)
                            .commit()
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
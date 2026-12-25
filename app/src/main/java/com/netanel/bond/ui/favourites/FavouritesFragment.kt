package com.netanel.bond.ui.favourites

import android.os.Bundle
import android.view.View
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.view.updatePadding
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.RecyclerView
import com.netanel.bond.R
import com.netanel.bond.data.Book
import com.netanel.bond.databinding.FragmentFavouritesBinding
import com.netanel.bond.navigation.FavouritesRoute
import com.netanel.bond.navigation.toDetailRoute
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

/** The XML screen. The binding is local to [onViewCreated], so it cannot outlive the view. */
@AndroidEntryPoint
class FavouritesFragment : Fragment(R.layout.fragment_favourites) {

    private val viewModel: FavouritesViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val binding = FragmentFavouritesBinding.bind(view)
        applyWindowInsets(binding)
        setUpToolbar(binding)

        val adapter = FavouritesAdapter(::openDetail)
        // Keeps the scroll position until the list is back after returning from Detail.
        adapter.stateRestorationPolicy = RecyclerView.Adapter.StateRestorationPolicy.PREVENT_WHEN_EMPTY
        binding.list.adapter = adapter
        binding.list.addItemDecoration(
            DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL),
        )

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect { state ->
                    adapter.submitList(state.books.orEmpty())
                    binding.list.isVisible = !state.books.isNullOrEmpty()
                    binding.empty.isVisible = state.books?.isEmpty() == true
                }
            }
        }
    }

    private fun setUpToolbar(binding: FragmentFavouritesBinding) {
        binding.toolbar.navigationIcon =
            ContextCompat.getDrawable(requireContext(), R.drawable.ic_arrow_back)
                ?.mutate()
                ?.apply { setTint(ContextCompat.getColor(requireContext(), R.color.on_brand)) }
        binding.toolbar.setNavigationOnClickListener { findNavController().navigateUp() }
    }

    /** The app draws edge to edge, so an XML screen has to make room for the system bars itself. */
    private fun applyWindowInsets(binding: FragmentFavouritesBinding) {
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { root, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout(),
            )
            // The top bar's gradient stays edge to edge; only its content moves in.
            binding.topBar.updatePadding(left = bars.left, top = bars.top, right = bars.right)
            binding.list.updatePadding(left = bars.left, right = bars.right, bottom = bars.bottom)
            binding.empty.updatePadding(left = bars.left, right = bars.right, bottom = bars.bottom)
            insets
        }
    }

    private fun openDetail(book: Book) {
        val navController = findNavController()
        // A quick double tap must not stack two detail screens.
        if (navController.currentDestination?.hasRoute<FavouritesRoute>() == true) {
            navController.navigate(book.toDetailRoute())
        }
    }
}

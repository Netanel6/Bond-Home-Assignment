package com.netanel.bond.ui.search

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.fragment.findNavController
import com.netanel.bond.R
import com.netanel.bond.data.Book
import com.netanel.bond.navigation.FavouritesRoute
import com.netanel.bond.navigation.SearchRoute as SearchDestination
import com.netanel.bond.navigation.toDetailRoute
import com.netanel.bond.ui.theme.BondTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SearchFragment : Fragment() {

    private val viewModel: SearchViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View = ComposeView(requireContext()).apply {
        id = R.id.search_compose_view
        setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
        setContent {
            BondTheme { SearchRoute(viewModel, onBookClick = ::openDetail, onFavouritesClick = ::openFavourites) }
        }
    }

    private fun openDetail(book: Book) = navigateOnce(book.toDetailRoute())

    private fun openFavourites() = navigateOnce(FavouritesRoute)

    /** A quick double tap must not stack two screens. */
    private fun navigateOnce(route: Any) {
        val navController = findNavController()
        if (navController.currentDestination?.hasRoute<SearchDestination>() == true) {
            navController.navigate(route)
        }
    }
}

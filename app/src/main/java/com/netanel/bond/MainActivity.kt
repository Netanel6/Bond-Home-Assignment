package com.netanel.bond

import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.createGraph
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.fragment.fragment
import com.netanel.bond.logging.AppLogger
import com.netanel.bond.navigation.DetailRoute
import com.netanel.bond.navigation.FavouritesRoute
import com.netanel.bond.navigation.SearchRoute
import com.netanel.bond.ui.detail.DetailFragment
import com.netanel.bond.ui.favourites.FavouritesFragment
import com.netanel.bond.ui.search.SearchFragment
import dagger.hilt.android.AndroidEntryPoint

private const val TAG = "MainActivity"

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppLogger.d(TAG) { "Created, restored=${savedInstanceState != null}" }
        // The top bar behind the status bar is always dark, so its icons are always light.
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))
        setContentView(R.layout.activity_main)

        val navHost = supportFragmentManager.findFragmentById(R.id.nav_host) as NavHostFragment
        navHost.navController.graph =
            navHost.navController.createGraph(startDestination = SearchRoute) {
                fragment<SearchFragment, SearchRoute>()
                fragment<DetailFragment, DetailRoute>()
                fragment<FavouritesFragment, FavouritesRoute>()
            }
    }
}

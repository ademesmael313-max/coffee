package com.yourcoffeeshop.loyalty

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.yourcoffeeshop.loyalty.ui.screens.*
import com.yourcoffeeshop.loyalty.ui.theme.CoffeeTheme
import com.yourcoffeeshop.loyalty.viewmodel.CoffeeViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); setContent { CoffeeTheme { Surface { CoffeeApp() } } } }
}

@Composable private fun CoffeeApp(vm: CoffeeViewModel = viewModel()) {
    val nav = rememberNavController()
    val current = nav.currentBackStackEntryAsState().value?.destination?.route ?: "home"
    val go: (String) -> Unit = { route -> nav.navigate(route) { launchSingleTop = true; restoreState = true } }
    androidx.compose.material3.Scaffold(
        bottomBar = { CoffeeBottomBar(current) { route -> nav.navigate(route) { popUpTo(nav.graph.findStartDestination().id) { saveState = true }; launchSingleTop = true; restoreState = true } } }
    ) { padding ->
        NavHost(navController = nav, startDestination = "home", modifier = androidx.compose.ui.Modifier.padding(padding)) {
            composable("home") { HomeScreen(vm, go) }
            composable("tiers") { TiersScreen(vm) }
            composable("spin") { SpinWheelScreen(vm) }
            composable("scratch") { ScratchCardScreen(vm) }
            composable("referral") { ReferralScreen(vm) }
            composable("leaderboard") { LeaderboardScreen(vm) }
            composable("offers") { OffersScreen(vm) }
            composable("menu") { MenuRewardsScreen(vm) }
        }
    }
}

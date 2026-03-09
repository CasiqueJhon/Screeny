package com.tmdb.app.presentation.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.*
import androidx.navigation.compose.*
import com.tmdb.app.presentation.screens.*

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Search : Screen("search")
    object Favorites : Screen("favorites")
    object Profile : Screen("profile")
    object Login : Screen("login")
    object Register : Screen("register")
    object MovieDetail : Screen("movie_detail/{movieId}") {
        fun createRoute(movieId: Int) = "movie_detail/$movieId"
    }
    object TVDetail : Screen("tv_detail/{tvId}") {
        fun createRoute(tvId: Int) = "tv_detail/$tvId"
    }
    object ActorDetail : Screen("actor_detail/{actorId}") {
        fun createRoute(actorId: Int) = "actor_detail/$actorId"
    }
}

data class BottomNavItem(
    val screen: Screen,
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

@Composable
fun AppNavigation(
    onThemeChange: ((Boolean) -> Unit)? = null
) {
    val navController = rememberNavController()
    val bottomItems = listOf(
        BottomNavItem(Screen.Home, "Home", Icons.Filled.Home),
        BottomNavItem(Screen.Search, "Buscar", Icons.Filled.Search),
        BottomNavItem(Screen.Favorites, "Favoritas", Icons.Filled.Favorite),
        BottomNavItem(Screen.Profile, "Perfil", Icons.Filled.Person)
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val hideBottomBarRoutes = listOf(
        Screen.Login.route,
        Screen.Register.route
    )
    val showBottomBar = currentRoute !in hideBottomBarRoutes

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomItems.forEach { item ->
                        NavigationBarItem(
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) },
                            selected = currentRoute == item.screen.route,
                            onClick = {
                                navController.navigate(item.screen.route) {
                                    popUpTo(navController.graph.startDestinationId) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(paddingValues)
        ) {
            composable(Screen.Home.route) {
                HomeScreen(
                    onMovieClick = { movieId ->
                        navController.navigate(Screen.MovieDetail.createRoute(movieId))
                    },
                    onTVShowClick = { tvId ->
                        navController.navigate(Screen.TVDetail.createRoute(tvId))
                    }
                )
            }
            composable(Screen.Search.route) {
                SearchScreen(
                    onMovieClick = { movieId ->
                        navController.navigate(Screen.MovieDetail.createRoute(movieId))
                    },
                    onTVShowClick = { tvId ->
                        navController.navigate(Screen.TVDetail.createRoute(tvId))
                    }
                )
            }
            composable(Screen.Favorites.route) {
                FavoritesScreen(
                    onMovieClick = { movieId ->
                        navController.navigate(Screen.MovieDetail.createRoute(movieId))
                    },
                    onTVShowClick = { tvId ->
                        navController.navigate(Screen.TVDetail.createRoute(tvId))
                    }
                )
            }
            composable(Screen.Profile.route) {
                ProfileScreen(
                    onNavigateToLogin = {
                        navController.navigate(Screen.Login.route)
                    },
                    onNavigateToRegister = {
                        navController.navigate(Screen.Register.route)
                    },
                    onLogout = {
                        navController.navigate(Screen.Profile.route) {
                            popUpTo(Screen.Profile.route) { inclusive = true }
                        }
                    },
                    onThemeChange = onThemeChange
                )
            }
            composable(Screen.Login.route) {
                LoginScreen(
                    onLoginSuccess = {
                        navController.popBackStack()
                        navController.navigate(Screen.Profile.route)
                    },
                    onRegisterClick = {
                        navController.navigate(Screen.Register.route)
                    },
                    onGuestClick = {
                        navController.popBackStack()
                    },
                    onBackClick = {
                        navController.popBackStack()
                    }
                )
            }
            composable(Screen.Register.route) {
                RegisterScreen(
                    onRegisterSuccess = {
                        navController.popBackStack()
                        navController.navigate(Screen.Profile.route)
                    },
                    onBackClick = {
                        navController.popBackStack()
                    }
                )
            }
            composable(
                route = Screen.MovieDetail.route,
                arguments = listOf(navArgument("movieId") { type = NavType.IntType })
            ) { backStackEntry ->
                val movieId = backStackEntry.arguments?.getInt("movieId") ?: return@composable
                MovieDetailScreen(
                    movieId = movieId,
                    onBack = { navController.popBackStack() },
                    onNavigateToRegister = {
                        navController.navigate(Screen.Register.route)
                    },
                    onActorClick = { actorId ->
                        navController.navigate(Screen.ActorDetail.createRoute(actorId))
                    },
                    onMovieClick = { similarMovieId ->
                        navController.navigate(Screen.MovieDetail.createRoute(similarMovieId)) {
                            popUpTo(Screen.MovieDetail.route) { inclusive = false }
                        }
                    }
                )
            }
            composable(
                route = Screen.TVDetail.route,
                arguments = listOf(navArgument("tvId") { type = NavType.IntType })
            ) { backStackEntry ->
                val tvId = backStackEntry.arguments?.getInt("tvId") ?: return@composable
                TVDetailScreen(
                    tvId = tvId,
                    onBack = { navController.popBackStack() },
                    onNavigateToRegister = {
                        navController.navigate(Screen.Register.route)
                    },
                    onActorClick = { actorId ->
                        navController.navigate(Screen.ActorDetail.createRoute(actorId))
                    }
                )
            }
            composable(
                route = Screen.ActorDetail.route,
                arguments = listOf(navArgument("actorId") { type = NavType.IntType })
            ) { backStackEntry ->
                val actorId = backStackEntry.arguments?.getInt("actorId") ?: return@composable
                ActorDetailScreen(
                    actorId = actorId,
                    onBack = { navController.popBackStack() },
                    onMovieClick = { movieId ->
                        navController.navigate(Screen.MovieDetail.createRoute(movieId)) {
                            popUpTo(Screen.ActorDetail.route) { saveState = true }
                        }
                    },
                    onTVShowClick = { tvId ->
                        navController.navigate(Screen.TVDetail.createRoute(tvId)) {
                            popUpTo(Screen.ActorDetail.route) { saveState = true }
                        }
                    }
                )
            }
        }
    }
}

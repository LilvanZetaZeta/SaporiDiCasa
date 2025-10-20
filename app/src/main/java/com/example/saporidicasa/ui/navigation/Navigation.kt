package com.example.saporidicasa.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.saporidicasa.ui.screens.*
import com.example.saporidicasa.viewModel.AppViewModelFactory
import com.example.saporidicasa.viewModel.HomeViewModel
import com.example.saporidicasa.viewModel.UserViewModel
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.navigation.NavType
import com.example.saporidicasa.viewModel.AuthViewModel
import com.example.saporidicasa.viewModel.AuthState
import com.example.saporidicasa.data.api.FirebaseClient

sealed class Screen(val route: String, val label: String, val icon: ImageVector, val title: String? = null) {
    object Home : Screen("home", "Home", Icons.Default.Home, "Sapore di Casa")
    object Favorites : Screen("favorites", "Favoritos", Icons.Default.Favorite, "Mis Favoritos")
    object UserDetail : Screen("user_detail/{userId}", "Perfil", Icons.Default.Person, "Mi Perfil") {
        fun createRoute(userId: String) = "user_detail/$userId"
    }
    object RecipeDetail : Screen("recipe_detail/{recipeId}", "Detalle", Icons.Default.Home, "Detalle de la Receta") {
        fun createRoute(recipeId: String) = "recipe_detail/$recipeId"
    }
    object AddRecipe : Screen("add_recipe/{userId}", "Añadir Receta", Icons.Default.Home, "Añadir Receta") {
        fun createRoute(userId: String) = "add_recipe/$userId"
    }
    object EditRecipe : Screen("edit_recipe/{recipeId}", "Editar Receta", Icons.Default.Home, "Editar Receta") {
        fun createRoute(recipeId: String) = "edit_recipe/$recipeId"
    }
}

@Composable
fun RecipeApp() {
    val authViewModel: AuthViewModel = viewModel(factory = AppViewModelFactory())
    val authState by authViewModel.authState.collectAsState()

    when (authState) {
        is AuthState.Authenticated -> MainAppScreen(authViewModel = authViewModel)
        is AuthState.Unauthenticated, is AuthState.Error, is AuthState.RegistrationSuccess -> AuthNavigation(authViewModel = authViewModel)
        is AuthState.Loading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        }
    }
}

@Composable
fun AuthNavigation(authViewModel: AuthViewModel) {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "login") {
        composable("login") { LoginScreen(navController = navController, authViewModel = authViewModel) }
        composable("register") { RegisterScreen(navController = navController, authViewModel = authViewModel) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScreen(authViewModel: AuthViewModel) {
    val navController = rememberNavController()
    var isSearchVisible by remember { mutableStateOf(false) }
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val currentScreen = listOf(Screen.Home, Screen.Favorites, Screen.UserDetail, Screen.RecipeDetail, Screen.AddRecipe, Screen.EditRecipe).find { it.route == currentDestination?.route }
    val topLevelDestinations = setOf(Screen.Home.route, Screen.Favorites.route, Screen.UserDetail.route)
    val showBackButton = currentDestination?.route !in topLevelDestinations

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(currentScreen?.title ?: "") },
                navigationIcon = {
                    if (showBackButton) {
                        IconButton(onClick = { navController.navigateUp() }) {
                            Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                        }
                    }
                }
            )
        },
        bottomBar = { AppBottomBar(navController = navController, onSearchClick = { isSearchVisible = !isSearchVisible }) }
    ) { padding ->
        AppNavHost(
            navController = navController,
            authViewModel = authViewModel,
            modifier = Modifier.padding(padding),
            isSearchVisible = isSearchVisible
        )
    }
}

@Composable
fun AppBottomBar(navController: NavController, onSearchClick: () -> Unit) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    NavigationBar {
        val navigationItems = listOf(Screen.Home, Screen.Favorites)
        navigationItems.forEach { screen ->
            val isSelected = currentDestination?.hierarchy?.any { it.route == screen.route } == true
            NavigationBarItem(icon = { Icon(screen.icon, contentDescription = screen.label) }, label = { Text(screen.label) }, selected = isSelected, onClick = { navController.navigate(screen.route) { popUpTo(navController.graph.findStartDestination().id) { saveState = true }; launchSingleTop = true; restoreState = !isSelected } })
        }
        val isProfileSelected = currentDestination?.hierarchy?.any { it.route == Screen.UserDetail.route } == true
        NavigationBarItem(
            icon = { Icon(Screen.UserDetail.icon, contentDescription = Screen.UserDetail.label) },
            label = { Text(Screen.UserDetail.label) },
            selected = isProfileSelected,
            onClick = {
                val currentUserId = FirebaseClient.auth.currentUser?.uid
                if (currentUserId != null) {
                    navController.navigate(Screen.UserDetail.createRoute(currentUserId)) { popUpTo(navController.graph.findStartDestination().id) { saveState = true }; launchSingleTop = true; restoreState = !isProfileSelected }
                }
            }
        )
        NavigationBarItem(icon = { Icon(Icons.Default.Search, contentDescription = "Buscar") }, label = { Text("Buscar") }, selected = false, onClick = onSearchClick)
    }
}

@Composable
fun AppNavHost(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    modifier: Modifier = Modifier,
    isSearchVisible: Boolean
) {
    val appViewModelFactory = AppViewModelFactory()
    val homeViewModel: HomeViewModel = viewModel(factory = appViewModelFactory)
    val userViewModel: UserViewModel = viewModel(factory = appViewModelFactory)

    NavHost(navController = navController, startDestination = Screen.Home.route, modifier = modifier) {
        composable(Screen.Home.route) { HomeScreen(homeViewModel = homeViewModel, navController = navController, isSearchVisible = isSearchVisible) }
        composable(Screen.Favorites.route) { FavoritesScreen(homeViewModel = homeViewModel, navController = navController) }
        composable(route = Screen.UserDetail.route, arguments = listOf(navArgument("userId") { type = NavType.StringType })) { backStackEntry ->
            val userId = backStackEntry.arguments?.getString("userId")
            if (userId != null) {
                UserDetailScreen(userId = userId, userViewModel = userViewModel, authViewModel = authViewModel, navController = navController)
            } else Text("Usuario no encontrado")
        }

        // --- ESTA ES LA SECCIÓN CORREGIDA ---
        composable(
            route = Screen.RecipeDetail.route,
            arguments = listOf(navArgument("recipeId") { type = NavType.StringType })
        ) { backStackEntry ->
            val recipeId = backStackEntry.arguments?.getString("recipeId")
            if (recipeId != null) {
                // Ahora se pasa el 'recipeId' directamente a la pantalla de detalle.
                RecipeDetailScreen(
                    recipeId = recipeId,
                    navController = navController,
                    homeViewModel = homeViewModel
                )
            } else {
                Text("ID de receta no encontrado")
            }
        }

        composable(route = Screen.AddRecipe.route, arguments = listOf(navArgument("userId") { type = NavType.StringType })) { backStackEntry ->
            val userId = backStackEntry.arguments?.getString("userId")
            if (userId != null) AddEditRecipeScreen(userId = userId, userViewModel = userViewModel, navController = navController)
        }
        composable(route = Screen.EditRecipe.route, arguments = listOf(navArgument("recipeId") { type = NavType.StringType })) { backStackEntry ->
            val recipeId = backStackEntry.arguments?.getString("recipeId")
            val allRecipes by homeViewModel.recipes.collectAsState()
            val recipeToEdit = remember(allRecipes, recipeId) { allRecipes.find { it.id == recipeId } }
            if (recipeToEdit != null) {
                AddEditRecipeScreen(userViewModel = userViewModel, navController = navController, existingRecipe = recipeToEdit)
            } else {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    if (allRecipes.isNotEmpty()) Text("Receta no encontrada.") else CircularProgressIndicator()
                }
            }
        }
    }
}
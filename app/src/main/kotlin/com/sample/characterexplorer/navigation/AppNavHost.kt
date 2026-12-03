package com.sample.characterexplorer.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.sample.characterexplorer.feature.characters.CharactersScreen
import com.sample.characterexplorer.feature.detail.CharacterDetailScreen
import com.sample.characterexplorer.feature.favorites.FavoritesScreen

@Composable
fun AppNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
) {
    val openCharacter: (Int) -> Unit = { id -> navController.navigate(CharacterDetailRoute(characterId = id)) }

    NavHost(
        navController = navController,
        startDestination = CharactersRoute,
        modifier = modifier,
    ) {
        composable<CharactersRoute> {
            CharactersScreen(onCharacterClick = openCharacter)
        }
        composable<FavoritesRoute> {
            FavoritesScreen(onCharacterClick = openCharacter)
        }
        composable<CharacterDetailRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<CharacterDetailRoute>()
            CharacterDetailScreen(
                characterId = route.characterId,
                onNavigateUp = navController::navigateUp,
            )
        }
    }
}

/** Switches tab while keeping a single copy of each tab and restoring its previous state. */
fun NavHostController.navigateToTopLevelDestination(destination: TopLevelDestination) {
    navigate(destination.route) {
        popUpTo(graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}

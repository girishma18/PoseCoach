package com.posecoach.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.posecoach.data.repository.PoseRepository
import com.posecoach.ui.screens.CameraCoachScreen
import com.posecoach.ui.screens.CategoryScreen
import com.posecoach.ui.screens.FavoritesScreen
import com.posecoach.ui.screens.HistoryScreen
import com.posecoach.ui.screens.HomeScreen
import com.posecoach.ui.screens.PoseDetailScreen
import com.posecoach.ui.screens.PoseListScreen
import com.posecoach.ui.screens.viewmodel.CameraCoachViewModel
import com.posecoach.ui.screens.viewmodel.FavoritesViewModel
import com.posecoach.ui.screens.viewmodel.HistoryViewModel
import com.posecoach.ui.screens.viewmodel.PoseDetailViewModel
import com.posecoach.ui.screens.viewmodel.PoseLibraryViewModel

@Composable
fun PoseCoachNavGraph(repository: PoseRepository) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "home") {
        composable("home") {
            HomeScreen(
                onOpenCategories = { navController.navigate("categories") },
                onOpenHistory = { navController.navigate("history") },
                onOpenFavorites = { navController.navigate("favorites") }
            )
        }

        composable("categories") {
            val vm: PoseLibraryViewModel = viewModel(factory = PoseLibraryViewModel.factory(repository))
            CategoryScreen(
                categories = vm.categories,
                onCategoryClick = { category -> navController.navigate("poses/$category") }
            )
        }

        composable(
            route = "poses/{category}",
            arguments = listOf(navArgument("category") { type = NavType.StringType })
        ) { backStackEntry ->
            val category = backStackEntry.arguments?.getString("category") ?: "Casual"
            val vm: PoseLibraryViewModel = viewModel(factory = PoseLibraryViewModel.factory(repository))
            PoseListScreen(
                category = category,
                poses = vm.posesByCategory(category),
                favorites = vm.favoritePoseIds,
                onToggleFavorite = vm::toggleFavorite,
                onPoseClick = { poseId -> navController.navigate("pose/$poseId") }
            )
        }

        composable(
            route = "pose/{poseId}",
            arguments = listOf(navArgument("poseId") { type = NavType.StringType })
        ) { backStackEntry ->
            val poseId = backStackEntry.arguments?.getString("poseId") ?: return@composable
            val vm: PoseDetailViewModel = viewModel(factory = PoseDetailViewModel.factory(repository, poseId))
            PoseDetailScreen(
                pose = vm.pose,
                onStartCamera = { navController.navigate("camera/$poseId") }
            )
        }

        composable(
            route = "camera/{poseId}",
            arguments = listOf(navArgument("poseId") { type = NavType.StringType })
        ) { backStackEntry ->
            val poseId = backStackEntry.arguments?.getString("poseId") ?: return@composable
            val vm: CameraCoachViewModel = viewModel(factory = CameraCoachViewModel.factory(repository, poseId))
            CameraCoachScreen(viewModel = vm)
        }

        composable("history") {
            val vm: HistoryViewModel = viewModel(factory = HistoryViewModel.factory(repository))
            HistoryScreen(sessions = vm.sessions)
        }

        composable("favorites") {
            val vm: FavoritesViewModel = viewModel(factory = FavoritesViewModel.factory(repository))
            FavoritesScreen(poses = vm.favoritePoses)
        }
    }
}

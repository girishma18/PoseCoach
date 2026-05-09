package com.posecoach.ui.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.posecoach.camera.CameraScreen
import com.posecoach.ui.screens.CategoryScreen
import com.posecoach.ui.screens.FavoritesScreen
import com.posecoach.ui.screens.HistoryScreen
import com.posecoach.ui.screens.HomeScreen
import com.posecoach.ui.screens.PoseDetailScreen
import com.posecoach.ui.screens.PoseLibraryScreen
import com.posecoach.ui.screens.SuggestionScreen
import com.posecoach.viewmodel.FavoritesViewModel
import com.posecoach.viewmodel.HistoryViewModel
import com.posecoach.viewmodel.PoseDetailViewModel
import com.posecoach.viewmodel.PoseViewModel
import com.posecoach.viewmodel.SuggestionViewModel

/** Occasion categories — matches occasion_val enum in Supabase schema. */
private val POSE_CATEGORIES = listOf("Wedding", "Casual", "Travel", "Festival", "Party")

/**
 * Application navigation graph.
 *
 * Routes:
 *  home         → HomeScreen
 *  poses        → PoseLibraryScreen (Trending + Latest)
 *  pose/{id}    → PoseDetailScreen
 *  suggest      → SuggestionScreen
 *  camera       → CameraScreen (optional poseName param)
 *  categories   → CategoryScreen
 *  favorites    → FavoritesScreen
 *  history      → HistoryScreen
 */
@Composable
fun PoseCoachNavGraph() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "home") {

        composable("home") {
            HomeScreen(
                onBrowsePoses    = { navController.navigate("poses") },
                onSuggestPose    = { navController.navigate("suggest") },
                onOpenCamera     = { navController.navigate("camera") },
                onCategories     = { navController.navigate("categories") },
                onFavorites      = { navController.navigate("favorites") },
                onHistory        = { navController.navigate("history") }
            )
        }

        composable("poses") {
            val vm: PoseViewModel = hiltViewModel()
            PoseLibraryScreen(
                vm          = vm,
                onPoseClick = { id -> navController.navigate("pose/$id") },
                onBack      = { navController.popBackStack() }
            )
        }

        composable(
            route = "pose/{id}",
            arguments = listOf(navArgument("id") { type = NavType.StringType })
        ) {
            val vm: PoseDetailViewModel = hiltViewModel()
            PoseDetailScreen(
                vm            = vm,
                onTryThisPose = { poseId ->
                    vm.onTryThisPose()
                    val poseNameEncoded = Uri.encode(vm.pose.value?.name ?: "")
                    val poseIdEncoded = Uri.encode(poseId)
                    navController.navigate("camera?poseName=$poseNameEncoded&poseId=$poseIdEncoded")
                },
                onBack        = { navController.popBackStack() }
            )
        }

        composable("suggest") {
            val vm: SuggestionViewModel = hiltViewModel()
            SuggestionScreen(
                viewModel   = vm,
                onPoseClick = { id -> navController.navigate("pose/$id") },
                onBack      = { navController.popBackStack() }
            )
        }

        composable(
            route = "camera?poseName={poseName}&poseId={poseId}",
            arguments = listOf(
                navArgument("poseName") {
                    type         = NavType.StringType
                    defaultValue = ""
                    nullable     = true
                },
                navArgument("poseId") {
                    type         = NavType.StringType
                    defaultValue = ""
                    nullable     = true
                }
            )
        ) { back ->
            val poseName = back.arguments?.getString("poseName") ?: ""
            val poseId = back.arguments?.getString("poseId")
            CameraScreen(
                poseName = poseName,
                poseId = poseId,
                onPoseSelectedForGuidance = { pose ->
                    val poseNameEncoded = Uri.encode(pose.name)
                    val poseIdEncoded = Uri.encode(pose.id)
                    navController.navigate("camera?poseName=$poseNameEncoded&poseId=$poseIdEncoded")
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable("categories") {
            CategoryScreen(
                categories      = POSE_CATEGORIES,
                onCategoryClick = { category ->
                    // Navigate to suggest screen pre-filtered by occasion
                    navController.navigate("suggest")
                }
            )
        }

        composable("favorites") {
            val vm: FavoritesViewModel = hiltViewModel()
            FavoritesScreen(
                poses       = vm.favoritePoses,
                onPoseClick = { id -> navController.navigate("pose/$id") }
            )
        }

        composable("history") {
            val vm: HistoryViewModel = hiltViewModel()
            HistoryScreen(sessions = vm.sessions)
        }
    }
}

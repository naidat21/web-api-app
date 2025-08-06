// package com.example.zavrsnimobilne.navigation
// import ...

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.NavType // DODATO ZA NAV ARGUMENTE
import androidx.navigation.navArgument // DODATO ZA NAV ARGUMENTE
import com.example.zavrsnimobilne.navigation.Routes
import com.example.zavrsnimobilne.ui.components.MainScaffold
import com.example.zavrsnimobilne.ui.screens.chart.IssuedChartScreen
import com.example.zavrsnimobilne.ui.screens.favorites.FavoritesScreen

import com.example.zavrsnimobilne.ui.screens.splash.SplashScreen
import com.example.zavrsnimobilne.ui.screens.home.HomeScreen
import com.example.zavrsnimobilne.ui.screens.issued.IssuedDLScreen
import com.example.zavrsnimobilne.ui.screens.requests.DLRequestScreen // DODATO: Za DLRequestScreen
import com.example.zavrsnimobilne.ui.screens.issued.IssuedDLDetailsScreen // DODATO: Za IssuedDLDetailsScreen
import com.example.zavrsnimobilne.ui.screens.requests.DLRequestDetailsScreen // DODATO: Za DLRequestDetailsScreen


@Composable
fun AppNavGraph(
    navController: NavHostController,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit) {
    NavHost(navController = navController, startDestination = Routes.SPLASH) {

        composable(Routes.SPLASH) {
            SplashScreen(navController)
        }

        composable(Routes.HOME) {
            MainScaffold(navController, isDarkTheme, onToggleTheme) { padding ->
                HomeScreen(navController, padding)
            }
        }

        composable(Routes.ISSUED_DL) {
            MainScaffold(navController, isDarkTheme, onToggleTheme) { padding ->
                IssuedDLScreen(navController, padding)
            }
        }

        composable(Routes.REQUESTS_DL) {
            MainScaffold(navController, isDarkTheme, onToggleTheme) { padding ->
                DLRequestScreen(navController, padding)
            }
        }

        composable(Routes.CHART) {
            MainScaffold(navController, isDarkTheme, onToggleTheme) { padding ->
                IssuedChartScreen(padding)
            }
        }


        composable(Routes.FAVORITES) {
            MainScaffold(navController, isDarkTheme, onToggleTheme) {
                FavoritesScreen(navController)
            }
        }

        // --- Rute za DETALJE IZDATA VOZAČKA DOZVOLA ---
        composable(
            route = Routes.ISSUED_DL_DETAILS,
            arguments = listOf(
                navArgument("entity") { type = NavType.StringType },
                navArgument("canton") { type = NavType.StringType },
                navArgument("municipality") { type = NavType.StringType },
                navArgument("institution") { type = NavType.StringType },
                navArgument("year") { type = NavType.IntType },
                navArgument("month") { type = NavType.IntType },
                navArgument("updateDate") { type = NavType.StringType },
                navArgument("issuedMale") { type = NavType.IntType },
                navArgument("replacedMale") { type = NavType.IntType },
                navArgument("issuedFemale") { type = NavType.IntType },
                navArgument("replacedFemale") { type = NavType.IntType },
                navArgument("total") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            // Izvlačenje argumenata
            val entity = backStackEntry.arguments?.getString("entity") ?: "N/A"
            val canton = backStackEntry.arguments?.getString("canton") ?: "N/A"
            val municipality = backStackEntry.arguments?.getString("municipality") ?: "N/A"
            val institution = backStackEntry.arguments?.getString("institution") ?: "N/A"
            val year = backStackEntry.arguments?.getInt("year") ?: 0
            val month = backStackEntry.arguments?.getInt("month") ?: 0
            val updateDate = backStackEntry.arguments?.getString("updateDate") ?: "N/A"
            val issuedMale = backStackEntry.arguments?.getInt("issuedMale") ?: 0
            val replacedMale = backStackEntry.arguments?.getInt("replacedMale") ?: 0
            val issuedFemale = backStackEntry.arguments?.getInt("issuedFemale") ?: 0
            val replacedFemale = backStackEntry.arguments?.getInt("replacedFemale") ?: 0
            val total = backStackEntry.arguments?.getInt("total") ?: 0

            IssuedDLDetailsScreen(
                navController = navController,
                entity = entity,
                canton = canton,
                municipality = municipality,
                institution = institution,
                year = year,
                month = month,
                dateUpdate = updateDate,
                issuedFirstTimeMaleTotal = issuedMale,
                replacedMaleTotal = replacedMale,
                issuedFirstTimeFemaleTotal = issuedFemale,
                replacedFemaleTotal = replacedFemale,
                total = total
            )
        }

        // --- Rute za DETALJE ZAHTEVA ZA VOZAČKU DOZVOLU ---
        composable(
            route = Routes.REQUESTS_DL_DETAILS,
            arguments = listOf(
                navArgument("entity") { type = NavType.StringType },
                navArgument("canton") { type = NavType.StringType },
                navArgument("municipality") { type = NavType.StringType },
                navArgument("institution") { type = NavType.StringType },
                navArgument("year") { type = NavType.IntType },
                navArgument("month") { type = NavType.IntType },
                navArgument("updateDate") { type = NavType.StringType },
                navArgument("maleTotal") { type = NavType.IntType },
                navArgument("femaleTotal") { type = NavType.IntType },
                navArgument("total") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val entity = backStackEntry.arguments?.getString("entity") ?: "N/A"
            val canton = backStackEntry.arguments?.getString("canton") ?: "N/A"
            val municipality = backStackEntry.arguments?.getString("municipality") ?: "N/A"
            val institution = backStackEntry.arguments?.getString("institution") ?: "N/A"
            val year = backStackEntry.arguments?.getInt("year") ?: 0
            val month = backStackEntry.arguments?.getInt("month") ?: 0
            val updateDate = backStackEntry.arguments?.getString("updateDate") ?: "N/A"
            val maleTotal = backStackEntry.arguments?.getInt("maleTotal") ?: 0
            val femaleTotal = backStackEntry.arguments?.getInt("femaleTotal") ?: 0
            val total = backStackEntry.arguments?.getInt("total") ?: 0

            DLRequestDetailsScreen(
                navController = navController,
                entity = entity,
                canton = canton,
                municipality = municipality,
                institution = institution,
                year = year,
                month = month,
                dateUpdate = updateDate,
                maleTotal = maleTotal,
                femaleTotal = femaleTotal,
                total = total
            )
        }
    }
}
package com.nammakathey

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.nammakathey.data.local.JsonDataSource
import com.nammakathey.data.repository.BadgeRepository
import com.nammakathey.data.repository.HeroRepository
import com.nammakathey.ui.screens.badge.BadgeScreen
import com.nammakathey.ui.screens.district.DistrictScreen
import com.nammakathey.ui.screens.hero.HeroListScreen
import com.nammakathey.ui.screens.hero.HeroProfileScreen
import com.nammakathey.ui.screens.home.HomeScreen
import com.nammakathey.ui.screens.quiz.QuizScreen
import com.nammakathey.ui.screens.splash.SplashScreen
import com.nammakathey.ui.screens.statue.StatueFinderScreen
import com.nammakathey.ui.screens.storybook.StorybookScreen
import com.nammakathey.ui.theme.NammaKatheyTheme
import com.nammakathey.viewmodel.*

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val jsonDataSource = JsonDataSource(this)
        val heroRepo = HeroRepository(jsonDataSource)
        val badgeRepo = BadgeRepository(this)
        
        val languageViewModel = ViewModelProvider(this, LanguageViewModelFactory(this))[LanguageViewModel::class.java]
        val districtViewModel = ViewModelProvider(this, DistrictViewModelFactory(heroRepo))[DistrictViewModel::class.java]
        val heroViewModel = ViewModelProvider(this, HeroViewModelFactory(heroRepo))[HeroViewModel::class.java]
        val storyViewModel = ViewModelProvider(this, StorybookViewModelFactory(heroRepo))[StorybookViewModel::class.java]
        val quizViewModel = ViewModelProvider(this, QuizViewModelFactory(heroRepo, badgeRepo))[QuizViewModel::class.java]
        val badgeViewModel = ViewModelProvider(this, BadgeViewModelFactory(heroRepo, badgeRepo))[BadgeViewModel::class.java]

        setContent {
            NammaKatheyTheme {
                val navController = rememberNavController()
                val backStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = backStackEntry?.destination?.route

                Scaffold(
                    bottomBar = {
                        if (currentRoute in listOf("home", "districts", "badges")) {
                            NavigationBar {
                                NavigationBarItem(
                                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                                    label = { Text("Home") },
                                    selected = currentRoute == "home",
                                    onClick = { navController.navigate("home") }
                                )
                                NavigationBarItem(
                                    icon = { Icon(Icons.Default.List, contentDescription = "Districts") },
                                    label = { Text("Districts") },
                                    selected = currentRoute == "districts",
                                    onClick = { navController.navigate("districts") }
                                )
                                NavigationBarItem(
                                    icon = { Icon(Icons.Default.Star, contentDescription = "Badges") },
                                    label = { Text("Badges") },
                                    selected = currentRoute == "badges",
                                    onClick = { navController.navigate("badges") }
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    NavHost(navController = navController, startDestination = "splash", modifier = Modifier.padding(innerPadding)) {
                        composable("splash") {
                            SplashScreen { navController.navigate("home") { popUpTo("splash") { inclusive = true } } }
                        }
                        composable("home") {
                            HomeScreen(
                                languageViewModel = languageViewModel,
                                onNavigateToDistricts = { navController.navigate("districts") },
                                onNavigateToBadges = { navController.navigate("badges") }
                            )
                        }
                        composable("districts") {
                            DistrictScreen(
                                viewModel = districtViewModel,
                                languageViewModel = languageViewModel,
                                onNavigateToHeroes = { distId -> navController.navigate("heroList/$distId") }
                            )
                        }
                        composable("heroList/{districtId}") { backStackEntry ->
                            val distId = backStackEntry.arguments?.getString("districtId") ?: ""
                            HeroListScreen(
                                districtId = distId,
                                viewModel = districtViewModel,
                                languageViewModel = languageViewModel,
                                onNavigateToHeroProfile = { heroId -> navController.navigate("heroProfile/$distId/$heroId") }
                            )
                        }
                        composable("heroProfile/{districtId}/{heroId}") { backStackEntry ->
                            val distId = backStackEntry.arguments?.getString("districtId") ?: ""
                            val heroId = backStackEntry.arguments?.getString("heroId") ?: ""
                            HeroProfileScreen(
                                districtId = distId,
                                heroId = heroId,
                                viewModel = heroViewModel,
                                languageViewModel = languageViewModel,
                                onNavigateToStory = { navController.navigate("storybook/$distId/$heroId") },
                                onNavigateToMemorial = { navController.navigate("statueFinder/$distId/$heroId") }
                            )
                        }
                        composable("storybook/{districtId}/{heroId}") { backStackEntry ->
                            val distId = backStackEntry.arguments?.getString("districtId") ?: ""
                            val heroId = backStackEntry.arguments?.getString("heroId") ?: ""
                            StorybookScreen(
                                districtId = distId,
                                heroId = heroId,
                                viewModel = storyViewModel,
                                languageViewModel = languageViewModel,
                                onNavigateToQuiz = { navController.navigate("quiz/$distId/$heroId") }
                            )
                        }
                        composable("quiz/{districtId}/{heroId}") { backStackEntry ->
                            val distId = backStackEntry.arguments?.getString("districtId") ?: ""
                            val heroId = backStackEntry.arguments?.getString("heroId") ?: ""
                            QuizScreen(
                                districtId = distId,
                                heroId = heroId,
                                viewModel = quizViewModel,
                                languageViewModel = languageViewModel,
                                onNavigateHome = { navController.navigate("home") { popUpTo("home") { inclusive = true } } }
                            )
                        }
                        composable("badges") {
                            BadgeScreen(viewModel = badgeViewModel, languageViewModel = languageViewModel)
                        }
                        composable("statueFinder/{districtId}/{heroId}") { backStackEntry ->
                            val distId = backStackEntry.arguments?.getString("districtId") ?: ""
                            val heroId = backStackEntry.arguments?.getString("heroId") ?: ""
                            StatueFinderScreen(
                                districtId = distId,
                                heroId = heroId,
                                viewModel = heroViewModel,
                                languageViewModel = languageViewModel
                            )
                        }
                    }
                }
            }
        }
    }
}

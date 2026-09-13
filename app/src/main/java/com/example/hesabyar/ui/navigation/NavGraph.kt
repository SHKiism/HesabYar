package com.example.hesabyar.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.example.hesabyar.ui.auth.LoginScreen
import com.example.hesabyar.ui.auth.LoginViewModel
import com.example.hesabyar.ui.auth.SignUpScreen
import com.example.hesabyar.ui.auth.SignUpViewModel
import com.example.hesabyar.ui.dashboard.DashboardScreen
import com.example.hesabyar.ui.dashboard.DashboardViewModel
import com.example.hesabyar.ui.history.HistoryContract
import com.example.hesabyar.ui.history.HistoryScreen
import com.example.hesabyar.ui.history.HistoryViewModel
import com.example.hesabyar.ui.profile.EditProfileScreen
import com.example.hesabyar.ui.profile.EditProfileViewModel
import com.example.hesabyar.ui.profile.ProfileScreen
import com.example.hesabyar.ui.profile.ProfileViewModel
import com.example.hesabyar.ui.settings.AboutScreen
import com.example.hesabyar.ui.settings.SettingsScreen
import com.example.hesabyar.ui.settings.SettingsViewModel
import com.example.hesabyar.ui.splash.SplashContract
import com.example.hesabyar.ui.splash.SplashScreen
import com.example.hesabyar.ui.splash.SplashViewModel
import com.example.hesabyar.ui.stats.StatsScreen
import com.example.hesabyar.ui.stats.StatsViewModel
import com.example.hesabyar.ui.transaction.AddTransactionContract
import com.example.hesabyar.ui.transaction.AddTransactionScreen
import com.example.hesabyar.ui.transaction.AddTransactionViewModel
import com.example.hesabyar.ui.transaction.TransactionDetailScreen
import com.example.hesabyar.ui.transaction.TransactionDetailViewModel
import kotlinx.serialization.Serializable

@Serializable object SplashRoute
@Serializable object LoginRoute
@Serializable object SignUpRoute
@Serializable object DashboardRoute
@Serializable data class HistoryRoute(val categoryId: Long? = null)
@Serializable object StatsRoute
@Serializable object ProfileRoute
@Serializable object SettingsRoute
@Serializable object EditProfileRoute
@Serializable object AboutRoute
@Serializable data class AddTransactionRoute(val transactionId: Long? = null, val type: String? = null)
@Serializable data class TransactionDetailRoute(val transactionId: Long)

@Composable
fun HesabYarNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = SplashRoute,
        modifier = modifier
    ) {
        composable<SplashRoute> {
            val viewModel: SplashViewModel = hiltViewModel()
            LaunchedEffect(viewModel) {
                viewModel.effect.collect { effect ->
                    when (effect) {
                        is SplashContract.Effect.NavigateToMain -> {
                            navController.navigate(LoginRoute) {
                                popUpTo(SplashRoute) { inclusive = true }
                            }
                        }
                        is SplashContract.Effect.NavigateToDashboard -> {
                            navController.navigate(DashboardRoute) {
                                popUpTo(SplashRoute) { inclusive = true }
                            }
                        }
                    }
                }
            }
            SplashScreen(viewModel = viewModel)
        }

        composable<LoginRoute> {
            val viewModel: LoginViewModel = hiltViewModel()
            LoginScreen(
                viewModel = viewModel,
                onSignUpClick = { navController.navigate(SignUpRoute) },
                onLoginSuccess = {
                    navController.navigate(DashboardRoute) {
                        popUpTo(LoginRoute) { inclusive = true }
                    }
                }
            )
        }

        composable<SignUpRoute> {
            val viewModel: SignUpViewModel = hiltViewModel()
            SignUpScreen(
                viewModel = viewModel,
                onLoginClick = { navController.navigate(LoginRoute) },
                onSignUpSuccess = {
                    navController.navigate(DashboardRoute) {
                        popUpTo(LoginRoute) { inclusive = true }
                    }
                }
            )
        }

        composable<DashboardRoute> {
            val viewModel: DashboardViewModel = hiltViewModel()
            DashboardScreen(
                viewModel = viewModel,
                onAddTransaction = { type -> navController.navigate(AddTransactionRoute(type = type)) },
                onNavigateToStats = { navController.navigate(StatsRoute) },
                onNavigateToHistory = { navController.navigate(HistoryRoute()) },
                onNavigateToProfile = { navController.navigate(ProfileRoute) },
                onTransactionClick = { id ->
                    navController.navigate(TransactionDetailRoute(id))
                }
            )
        }

        composable<HistoryRoute> { backStackEntry ->
            val route: HistoryRoute = backStackEntry.toRoute()
            val viewModel: HistoryViewModel = hiltViewModel()

            LaunchedEffect(route.categoryId) {
                if (route.categoryId != null) {
                    viewModel.handleIntent(HistoryContract.Intent.FilterSelected(route.categoryId))
                }
            }

            HistoryScreen(
                viewModel = viewModel,
                onDashboardClick = { navController.navigate(DashboardRoute) },
                onStatsClick = { navController.navigate(StatsRoute) },
                onProfileClick = { navController.navigate(ProfileRoute) },
                onAddTransaction = { navController.navigate(AddTransactionRoute()) },
                onTransactionClick = { id ->
                    navController.navigate(TransactionDetailRoute(id))
                }
            )
        }

        composable<StatsRoute> {
            val viewModel: StatsViewModel = hiltViewModel()
            StatsScreen(
                viewModel = viewModel,
                onDashboardClick = { navController.navigate(DashboardRoute) },
                onHistoryClick = { navController.navigate(HistoryRoute()) },
                onProfileClick = { navController.navigate(ProfileRoute) },
                onAddTransaction = { navController.navigate(AddTransactionRoute()) }
            )
        }

        composable<ProfileRoute> {
            val viewModel: ProfileViewModel = hiltViewModel()
            ProfileScreen(
                viewModel = viewModel,
                onDashboardClick = { navController.navigate(DashboardRoute) },
                onHistoryClick = { navController.navigate(HistoryRoute()) },
                onStatsClick = { navController.navigate(StatsRoute) },
                onSettingsClick = { navController.navigate(SettingsRoute) },
                onEditProfileClick = { navController.navigate(EditProfileRoute) },
                onLogoutClick = {
                    navController.navigate(LoginRoute) {
                        popUpTo(DashboardRoute) { inclusive = true }
                    }
                },
                onAddTransactionClick = { navController.navigate(AddTransactionRoute()) }
            )
        }

        composable<SettingsRoute> {
            val viewModel: SettingsViewModel = hiltViewModel()
            SettingsScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onAboutClick = { navController.navigate(AboutRoute) },
                onLogoutClick = {
                    navController.navigate(LoginRoute) {
                        popUpTo(DashboardRoute) { inclusive = true }
                    }
                }
            )
        }

        composable<EditProfileRoute> {
            val viewModel: EditProfileViewModel = hiltViewModel()
            EditProfileScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable<AboutRoute> {
            AboutScreen(
                onBack = { navController.popBackStack() }
            )
        }

        composable<AddTransactionRoute> { backStackEntry ->
            val route: AddTransactionRoute = backStackEntry.toRoute()
            val viewModel: AddTransactionViewModel = hiltViewModel()
            
            // If editing, load transaction
            LaunchedEffect(route.transactionId, route.type) {
                if (route.transactionId != null) {
                    viewModel.handleIntent(AddTransactionContract.Intent.LoadTransaction(route.transactionId))
                } else if (route.type != null) {
                    viewModel.handleIntent(AddTransactionContract.Intent.TypeChanged(route.type))
                }
            }

            AddTransactionScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable<TransactionDetailRoute> { backStackEntry ->
            val route: TransactionDetailRoute = backStackEntry.toRoute()
            val viewModel: TransactionDetailViewModel = hiltViewModel()
            TransactionDetailScreen(
                transactionId = route.transactionId,
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onEdit = { id -> navController.navigate(AddTransactionRoute(id)) },
                onCategoryClick = { categoryId ->
                    navController.navigate(HistoryRoute(categoryId = categoryId))
                }
            )
        }
    }
}

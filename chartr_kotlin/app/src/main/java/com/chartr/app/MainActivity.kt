package com.chartr.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.chartr.app.ui.screens.*
import com.chartr.app.ui.theme.ChartrTheme
import com.chartr.app.viewmodel.MainViewModel
import com.chartr.app.viewmodel.MainViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as ChartrApp

        setContent {
            ChartrTheme {
                val vm: MainViewModel = viewModel(factory = MainViewModelFactory(app.repository))
                val user by vm.user.collectAsState()
                val navController = rememberNavController()

                NavHost(navController = navController, startDestination = Routes.SPLASH) {

                    // ── Splash ────────────────────────────────────────────────
                    composable(Routes.SPLASH) {
                        SplashScreen(
                            isLoggedIn = if (user == null) null else true, // null = still loading
                            onFinished = { isLoggedIn ->
                                val dest = if (isLoggedIn) Routes.HOME else Routes.ONBOARDING
                                navController.navigate(dest) {
                                    popUpTo(Routes.SPLASH) { inclusive = true }
                                }
                            }
                        )
                    }

                    // ── Onboarding ────────────────────────────────────────────
                    composable(Routes.ONBOARDING) {
                        OnboardingScreen { name, phone, age ->
                            vm.register(name, phone, age)
                            navController.navigate(Routes.HOME) {
                                popUpTo(Routes.ONBOARDING) { inclusive = true }
                            }
                        }
                    }

                    // ── Home (tabs) ───────────────────────────────────────────
                    composable(Routes.HOME) {
                        HomeScreen(
                            vm          = vm,
                            onBookTicket = { navController.navigate(Routes.BOOK_TICKET) },
                            onBuyPass    = { navController.navigate(Routes.BUY_PASS) },
                            onTicketClick = { id -> navController.navigate(Routes.ticketDetail(id)) },
                            onPassClick   = { id -> navController.navigate(Routes.passDetail(id)) },
                            onLogout = {
                                vm.logout()
                                navController.navigate(Routes.ONBOARDING) {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        )
                    }

                    // ── Book Ticket ───────────────────────────────────────────
                    composable(Routes.BOOK_TICKET) {
                        BookTicketScreen(
                            vm     = vm,
                            onBack = { navController.popBackStack() },
                            onBooked = { ticketId ->
                                navController.navigate(Routes.ticketDetail(ticketId)) {
                                    popUpTo(Routes.BOOK_TICKET) { inclusive = true }
                                }
                            }
                        )
                    }

                    // ── Buy Pass ──────────────────────────────────────────────
                    composable(Routes.BUY_PASS) {
                        BuyPassScreen(
                            vm     = vm,
                            onBack = { navController.popBackStack() },
                            onBought = { passId ->
                                navController.navigate(Routes.passDetail(passId)) {
                                    popUpTo(Routes.BUY_PASS) { inclusive = true }
                                }
                            }
                        )
                    }

                    // ── Ticket Detail ─────────────────────────────────────────
                    composable(
                        Routes.TICKET_DETAIL,
                        arguments = listOf(navArgument("ticketId") { type = NavType.StringType })
                    ) { back ->
                        val ticketId = back.arguments?.getString("ticketId") ?: return@composable
                        TicketDetailScreen(
                            ticketId = ticketId, vm = vm,
                            onBack = { navController.popBackStack() },
                            onHome = {
                                navController.navigate(Routes.HOME) {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        )
                    }

                    // ── Pass Detail ───────────────────────────────────────────
                    composable(
                        Routes.PASS_DETAIL,
                        arguments = listOf(navArgument("passId") { type = NavType.StringType })
                    ) { back ->
                        val passId = back.arguments?.getString("passId") ?: return@composable
                        PassDetailScreen(
                            passId = passId, vm = vm,
                            onBack = { navController.popBackStack() },
                            onHome = {
                                navController.navigate(Routes.HOME) {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

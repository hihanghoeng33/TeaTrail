package com.example.coffeebliss.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.coffeebliss.TeaTrailApplication
import com.example.coffeebliss.data.model.UserRole
import com.example.coffeebliss.ui.admin.AddMemberScreen
import com.example.coffeebliss.ui.admin.AddTransactionScreen
import com.example.coffeebliss.ui.admin.AdminHomeScreen
import com.example.coffeebliss.ui.admin.AdminViewModel
import com.example.coffeebliss.ui.admin.MemberDetailScreen
import com.example.coffeebliss.ui.auth.AdminLoginScreen
import com.example.coffeebliss.ui.auth.AuthViewModel
import com.example.coffeebliss.ui.auth.LoginScreen
import com.example.coffeebliss.ui.auth.RegisterScreen
import com.example.coffeebliss.ui.member.MemberHomeScreen
import com.example.coffeebliss.ui.member.MemberViewModel
import com.example.coffeebliss.ui.member.OrderViewModel
import com.example.coffeebliss.ui.splash.SplashScreen

@Composable
fun TeaTrailNavHost(authViewModel: AuthViewModel) {
    val navController = rememberNavController()
    val container = (LocalContext.current.applicationContext as TeaTrailApplication).container
    val session by authViewModel.session.collectAsStateWithLifecycle()

    // Route to the correct area whenever the user signs in.
    LaunchedEffect(session) {
        val s = session ?: return@LaunchedEffect
        val target = if (s.role == UserRole.MEMBER) Routes.MEMBER_HOME else Routes.ADMIN_HOME
        navController.navigate(target) {
            popUpTo(navController.graph.id) { inclusive = true }
            launchSingleTop = true
        }
    }

    fun logoutToLogin() {
        authViewModel.logout()
        navController.navigate(Routes.LOGIN) {
            popUpTo(navController.graph.id) { inclusive = true }
            launchSingleTop = true
        }
    }

    NavHost(navController = navController, startDestination = Routes.SPLASH) {

        composable(Routes.SPLASH) {
            SplashScreen(onTimeout = {
                if (session == null) {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                }
            })
        }

        composable(Routes.LOGIN) {
            LoginScreen(
                viewModel = authViewModel,
                onNavigateRegister = { navController.navigate(Routes.REGISTER) },
                onNavigateAdmin = { navController.navigate(Routes.ADMIN_LOGIN) }
            )
        }

        composable(Routes.REGISTER) {
            RegisterScreen(viewModel = authViewModel, onBack = { navController.popBackStack() })
        }

        composable(Routes.ADMIN_LOGIN) {
            AdminLoginScreen(viewModel = authViewModel, onBack = { navController.popBackStack() })
        }

        // ---------------- Member area ----------------
        composable(Routes.MEMBER_HOME) {
            val memberId = session?.memberId
            if (memberId != null) {
                val vm: MemberViewModel = viewModel(
                    key = "member_$memberId",
                    factory = MemberViewModel.factory(container, memberId)
                )
                val orderVm: OrderViewModel = viewModel(
                    key = "order_$memberId",
                    factory = OrderViewModel.factory(container, memberId)
                )
                MemberHomeScreen(viewModel = vm, orderViewModel = orderVm, onLogout = { logoutToLogin() })
            }
        }

        // ---------------- Admin area ----------------
        composable(Routes.ADMIN_HOME) {
            val vm: AdminViewModel = viewModel(factory = AdminViewModel.factory(container))
            AdminHomeScreen(
                viewModel = vm,
                onAddMember = { navController.navigate(Routes.ADD_MEMBER) },
                onOpenMember = { id -> navController.navigate(Routes.memberDetail(id)) },
                onScanMember = { id -> navController.navigate(Routes.addTransaction(id)) },
                onLogout = { logoutToLogin() }
            )
        }

        composable(Routes.ADD_MEMBER) {
            val vm: AdminViewModel = viewModel(factory = AdminViewModel.factory(container))
            AddMemberScreen(viewModel = vm, onBack = { navController.popBackStack() })
        }

        composable(
            route = Routes.MEMBER_DETAIL,
            arguments = listOf(navArgument("memberId") { type = NavType.LongType })
        ) { backStackEntry ->
            val memberId = backStackEntry.arguments?.getLong("memberId") ?: return@composable
            val vm: MemberViewModel = viewModel(
                key = "detail_$memberId",
                factory = MemberViewModel.factory(container, memberId)
            )
            MemberDetailScreen(
                viewModel = vm,
                onAddTransaction = { navController.navigate(Routes.addTransaction(memberId)) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.ADD_TRANSACTION,
            arguments = listOf(navArgument("memberId") { type = NavType.LongType })
        ) { backStackEntry ->
            val memberId = backStackEntry.arguments?.getLong("memberId") ?: return@composable
            val vm: AdminViewModel = viewModel(
                key = "tx_$memberId",
                factory = AdminViewModel.factory(container)
            )
            AddTransactionScreen(
                viewModel = vm,
                memberId = memberId,
                onBack = { navController.popBackStack() }
            )
        }
    }
}

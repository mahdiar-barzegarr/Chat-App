package com.example.chatapp.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import androidx.navigation.NavHost
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.chatapp.ui.chat.login.LoginScreen
import com.example.chatapp.ui.chat.register.RegisterScreen

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
}


@Composable
fun NavigationGraph(
    navController: NavController = rememberNavController()
) {

    NavHost(
        navController = navController as NavHostController,
        startDestination = Routes.REGISTER
    ) {

        composable(Routes.REGISTER) {
            RegisterScreen(
                onLoginClick = { navController.navigate(Routes.LOGIN) },
                onRegisterSuccess = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onBackClick = { navController.popBackStack() },
                navController = navController
            )
        }

        composable(Routes.LOGIN) {
            LoginScreen(navController = navController)
        }


    }

    }
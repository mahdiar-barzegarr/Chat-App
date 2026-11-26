package com.example.chatapp.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import androidx.navigation.NavHost
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.chatapp.ui.chat.chatList.ChatListScreen
import com.example.chatapp.ui.chat.login.LoginScreen
import com.example.chatapp.ui.chat.newChat.NewChatScreen
import com.example.chatapp.ui.chat.profile.ProfileScreen
import com.example.chatapp.ui.chat.register.RegisterScreen
import com.example.chatapp.ui.chat.settings.SettingsScreen

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val CHATS = "chats"
    const val GROUPS = "groups"
    const val PROFILE = "profile"
    const val SETTINGS = "settings"

    const val NEW_CHAT = "new_chat"
}


@Composable
fun NavigationGraph(
    navController: NavController = rememberNavController()
) {

    NavHost(
        navController = navController as NavHostController,
        startDestination = Routes.LOGIN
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

        composable(Routes.CHATS) { ChatListScreen(navController = navController) }

        composable(Routes.NEW_CHAT) { NewChatScreen(navController = navController) }

        composable(Routes.PROFILE) { ProfileScreen(navController = navController) }

        composable(Routes.SETTINGS) { SettingsScreen(navController = navController) }


    }

    }
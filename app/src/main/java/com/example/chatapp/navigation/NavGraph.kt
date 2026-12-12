package com.example.chatapp.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.chatapp.ui.chat.chatList.ChatListScreen
import com.example.chatapp.ui.chat.login.LoginScreen
import com.example.chatapp.ui.chat.newChat.NewChatScreen
import com.example.chatapp.ui.profile.ProfileScreen
import com.example.chatapp.ui.chat.register.RegisterScreen
import com.example.chatapp.ui.settings.SettingsScreen
import com.example.chatapp.ui.chat.verify.VerifyScreen
import com.example.chatapp.ui.profile.profiledata.ProfileDataScreen
import com.example.chatapp.ui.setting.ChangePasswordScreen
import com.example.chatapp.ui.splash.SplashScreen

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val CHATS = "chats"
    const val GROUPS = "groups"
    const val PROFILE = "profile"
    const val PROFILE_DATA = "profile_data"
    const val SETTINGS = "settings"

    const val SPLASH = "splash"
    const val NEW_CHAT = "new_chat"

    const val CHANGE_PASSWORD = "change_password"

    const val VERIFY = "verify/{email}"
    fun verify(email: String) = "verify/${Uri.encode(email)}"
}


@Composable
fun NavigationGraph(
    navController: NavController = rememberNavController()
) {

    NavHost(
        navController = navController as NavHostController,
        startDestination = Routes.SPLASH
    ) {

        composable(Routes.SPLASH) { SplashScreen(navController) }

        composable(Routes.REGISTER) {
            RegisterScreen(
                onLoginClick = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onRegisterSuccess = {
                    navController.navigate(Routes.VERIFY) {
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

        composable(
            Routes.VERIFY,
            arguments = listOf(navArgument("email") { type = NavType.StringType })
        ) { VerifyScreen(navController = navController) }

        composable(Routes.CHANGE_PASSWORD) {
            ChangePasswordScreen(onBack = { navController.popBackStack() })
        }

        composable(Routes.PROFILE_DATA) { ProfileDataScreen(navController = navController) }


    }

    }
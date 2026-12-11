package com.example.chatapp.ui.chat.login

import com.example.chatapp.R
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.chatapp.navigation.Routes
import com.example.chatapp.ui.components.Brand
import com.example.chatapp.ui.components.ErrorRed
import com.example.chatapp.ui.components.LabeledField
import com.example.chatapp.ui.components.LinkColor
import com.example.chatapp.ui.components.MohandesiHeader
import com.example.chatapp.ui.components.ScreenBg
import com.example.chatapp.ui.components.TextLabel
import com.example.chatapp.ui.components.TextPrimary

@Composable
fun LoginScreen(
    viewModel: LoginViewModel = hiltViewModel(),
    navController: NavController,
) {
    val email by viewModel.email.collectAsStateWithLifecycle()
    val password by viewModel.password.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val errorMessage by viewModel.errorMessage.collectAsStateWithLifecycle()
    val isLoginSuccess by viewModel.isLoginSuccess.collectAsStateWithLifecycle()

    LaunchedEffect(isLoginSuccess) {
        if (isLoginSuccess)
            navController.navigate("chats") {
                popUpTo(Routes.LOGIN) { inclusive = true }
            }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenBg)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
    ) {
        Spacer(Modifier.height(40.dp))
        MohandesiHeader()
        Spacer(Modifier.height(28.dp))

        Text(stringResource(R.string.welcome_back), color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text(stringResource(R.string.login_subtitle), color = TextLabel, fontSize = 14.sp)

        Spacer(Modifier.height(24.dp))

        LabeledField(
            label = stringResource(R.string.email),
            value = email,
            onValueChange = viewModel::onEmailChanged,
            placeholder = stringResource(R.string.email_placeholder),
            keyboardType = KeyboardType.Email
        )

        Spacer(Modifier.height(18.dp))

        LabeledField(
            label = stringResource(R.string.password),
            value = password,
            onValueChange = viewModel::onPasswordChanged,
            placeholder = stringResource(R.string.password_placeholderr),
            keyboardType = KeyboardType.Password,
            isPassword = true,
            trailingLabel = {
                Text(
                    text = stringResource(R.string.forgot_password),
                    color = LinkColor,
                    fontSize = 13.sp,
                    modifier = Modifier.clickable { viewModel.onForgotPasswordClick() }
                )
            }
        )

        errorMessage?.let { msg ->
            Spacer(Modifier.height(10.dp))
            Text(msg, color = ErrorRed, fontSize = 12.sp)
        }

        Spacer(Modifier.height(20.dp))

        Button(
            onClick = viewModel::onLoginClick,
            enabled = !isLoading,
            colors = ButtonDefaults.buttonColors(
                containerColor = Brand,
                contentColor = TextPrimary,
                disabledContainerColor = Brand.copy(alpha = 0.6f)
            ),
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(vertical = 14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = TextPrimary,
                    strokeWidth = 2.dp
                )
            } else {
                Text(stringResource(R.string.login), fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            Text(stringResource(R.string.new_to_app) + " ", color = TextLabel, fontSize = 14.sp)
            Text(
                text = stringResource(R.string.create_account),
                color = LinkColor,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clickable {
                    navController.navigate(Routes.REGISTER) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                }
            )
        }
    }
}
package com.example.chatapp.ui.chat.register

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Devices.PIXEL_5
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.chatapp.ui.components.Brand
import com.example.chatapp.ui.components.ErrorRed
import com.example.chatapp.ui.components.LabeledField
import com.example.chatapp.ui.components.LinkColor
import com.example.chatapp.ui.components.MohandesiHeader
import com.example.chatapp.ui.components.ScreenBg
import com.example.chatapp.ui.components.TextLabel
import com.example.chatapp.ui.components.TextPrimary

@Composable
fun RegisterScreen(
    onBackClick: () -> Unit,
    onLoginClick: () -> Unit,
    onRegisterSuccess: () -> Unit,
    viewModel: RegisterViewModel = hiltViewModel(),
    navController: NavController,
) {
    val fullName by viewModel.fullName.collectAsStateWithLifecycle()
    val username by viewModel.username.collectAsStateWithLifecycle()
    val email by viewModel.email.collectAsStateWithLifecycle()
    val password by viewModel.password.collectAsStateWithLifecycle()
    val confirmPassword by viewModel.confirmPassword.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val errorMessage by viewModel.errorMessage.collectAsStateWithLifecycle()
    val isRegisterSuccess by viewModel.isRegisterSuccess.collectAsStateWithLifecycle()

    val passwordMismatch = confirmPassword.isNotEmpty() && password != confirmPassword

    LaunchedEffect(isRegisterSuccess) {
        if (isRegisterSuccess) {
            navController.navigate("home") {
                popUpTo("register") { inclusive = true }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenBg)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
    ) {
        Spacer(Modifier.height(40.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            MohandesiHeader()
        }

        Spacer(Modifier.height(28.dp))

        Text("Create your account", color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text("Join Mohandesi to start chatting.", color = TextLabel, fontSize = 14.sp)

        Spacer(Modifier.height(24.dp))

        LabeledField(
            label = "Name",
            value = fullName,
            onValueChange = viewModel::onFullNameChanged,
            placeholder = "Your name"
        )
        Spacer(Modifier.height(18.dp))

        LabeledField(
            label = "Username",
            value = username,
            onValueChange = viewModel::onUsernameChanged,
            placeholder = "username",
            keyboardType = KeyboardType.Ascii,
            hint = "People find you with this. Use letters, numbers and dots."
        )
        Spacer(Modifier.height(18.dp))

        LabeledField(
            label = "Email",
            value = email,
            onValueChange = viewModel::onEmailChanged,
            placeholder = "you@example.com",
            keyboardType = KeyboardType.Email
        )
        Spacer(Modifier.height(18.dp))

        LabeledField(
            label = "Password",
            value = password,
            onValueChange = viewModel::onPasswordChanged,
            placeholder = "At least 8 characters",
            keyboardType = KeyboardType.Password,
            isPassword = true
        )
        Spacer(Modifier.height(18.dp))

        LabeledField(
            label = "Confirm password",
            value = confirmPassword,
            onValueChange = viewModel::onConfirmPasswordChanged,
            placeholder = "Repeat your password",
            keyboardType = KeyboardType.Password,
            isPassword = true,
            error = if (passwordMismatch) "Passwords don't match." else null
        )

        if (!passwordMismatch) {
            errorMessage?.let { msg ->
                Spacer(Modifier.height(10.dp))
                Text(msg, color = ErrorRed, fontSize = 12.sp)
            }
        }

        Spacer(Modifier.height(20.dp))

        Button(
            onClick = viewModel::onCreateAccountClick,
            enabled = !isLoading,
            colors = ButtonDefaults.buttonColors(
                containerColor = Brand,
                contentColor = TextPrimary,
                disabledContainerColor = Brand.copy(alpha = 0.6f)
            ),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(38.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), color = TextPrimary, strokeWidth = 2.dp)
            } else {
                Text("Create account", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(Modifier.height(20.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 32.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            Text("Already have an account? ", color = TextLabel, fontSize = 14.sp)
            Text(
                text = "Log in",
                color = LinkColor,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clickable { onLoginClick() }
            )
        }
    }
}

@Preview(showBackground = true, device = PIXEL_5)
@Composable
fun PreviewRegister() {
    RegisterScreen({}, {}, {}, navController = rememberNavController())
}
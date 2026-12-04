package com.example.chatapp.ui.chat.register

import com.example.chatapp.R
import androidx.compose.ui.res.stringResource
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
        if (isRegisterSuccess)
            navController.navigate(Routes.verify(viewModel.email.value)) {
                popUpTo(Routes.REGISTER) { inclusive = true }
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

        Text(stringResource(R.string.register_title), color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text(stringResource(R.string.register_subtitle), color = TextLabel, fontSize = 14.sp)

        Spacer(Modifier.height(24.dp))

        LabeledField(
            label = stringResource(R.string.name),
            value = fullName,
            onValueChange = viewModel::onFullNameChanged,
            placeholder = stringResource(R.string.name_placeholder)
        )
        Spacer(Modifier.height(18.dp))

        LabeledField(
            label = stringResource(R.string.username),
            value = username,
            onValueChange = viewModel::onUsernameChanged,
            placeholder = stringResource(R.string.username_placeholder),
            keyboardType = KeyboardType.Ascii,
            hint = stringResource(R.string.username_hint)
        )
        Spacer(Modifier.height(18.dp))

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
            placeholder = stringResource(R.string.password_hint),
            keyboardType = KeyboardType.Password,
            isPassword = true
        )
        Spacer(Modifier.height(18.dp))

        LabeledField(
            label = stringResource(R.string.confirm_password),
            value = confirmPassword,
            onValueChange = viewModel::onConfirmPasswordChanged,
            placeholder = stringResource(R.string.confirm_password_placeholder),
            keyboardType = KeyboardType.Password,
            isPassword = true,
            error = if (passwordMismatch) stringResource(R.string.password_mismatch) else null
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
                Text(stringResource(R.string.create_account), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(Modifier.height(20.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 32.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            Text(stringResource(R.string.already_have_account) + " ", color = TextLabel, fontSize = 14.sp)
            Text(
                text = stringResource(R.string.login),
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
package com.example.chatapp.ui.chat.verify

import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.runtime.CompositionLocalProvider
import com.example.chatapp.R
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.chatapp.navigation.Routes
import com.example.chatapp.ui.components.Brand
import com.example.chatapp.ui.components.ErrorRed
import com.example.chatapp.ui.components.LinkColor
import com.example.chatapp.ui.components.MohandesiHeader
import com.example.chatapp.ui.components.ScreenBg
import com.example.chatapp.ui.components.TextLabel
import com.example.chatapp.ui.components.TextPrimary

// اگه توی components رنگ فیلد داری، اینا رو با همونا عوض کن
private val BoxBg = Color(0xFF181C24)
private val BoxBorder = Color(0xFF2A303B)

@Composable
fun VerifyScreen(
    viewModel: VerifyViewModel = hiltViewModel(),
    navController: NavController,
) {
    val code by viewModel.code.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val errorMessage by viewModel.errorMessage.collectAsStateWithLifecycle()
    val isVerified by viewModel.isVerified.collectAsStateWithLifecycle()
    val resendSeconds by viewModel.resendSeconds.collectAsStateWithLifecycle()

    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    LaunchedEffect(isVerified) {
        if (isVerified)
            navController.navigate(Routes.CHATS) {
                popUpTo(Routes.VERIFY) { inclusive = true }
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

        Text(stringResource(R.string.verify_email_title), color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text(
            stringResource(R.string.verify_code_instruction, VerifyViewModel.CODE_LENGTH),
            color = TextLabel,
            fontSize = 14.sp
        )
        Text(viewModel.email, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)

        Spacer(Modifier.height(28.dp))

        OtpField(
            value = code,
            length = VerifyViewModel.CODE_LENGTH,
            isError = errorMessage != null,
            enabled = !isLoading,
            onValueChange = viewModel::onCodeChanged,
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(focusRequester)
        )

        errorMessage?.let { msg ->
            Spacer(Modifier.height(10.dp))
            Text(msg, color = ErrorRed, fontSize = 12.sp)
        }

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = viewModel::onVerifyClick,
            enabled = !isLoading && code.length == VerifyViewModel.CODE_LENGTH,
            colors = ButtonDefaults.buttonColors(
                containerColor = Brand,
                contentColor = TextPrimary,
                disabledContainerColor = Brand.copy(alpha = 0.6f),
                disabledContentColor = TextPrimary.copy(alpha = 0.7f)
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
                Text(stringResource(R.string.verify), fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            Text(stringResource(R.string.didnt_get_code) + " ", color = TextLabel, fontSize = 14.sp)
            if (resendSeconds > 0) {
                Text(
                    text = stringResource(R.string.resend_in, resendSeconds),
                    color = TextLabel,
                    fontSize = 14.sp
                )
            } else {
                Text(
                    text = stringResource(R.string.resend),
                    color = LinkColor,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable { viewModel.onResendClick() }
                )
            }
        }
    }
}

@Composable
private fun OtpField(
    value: String,
    length: Int,
    isError: Boolean,
    enabled: Boolean,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.NumberPassword,
                imeAction = ImeAction.Done
            ),
            textStyle = TextStyle(color = Color.Transparent),
            cursorBrush = SolidColor(Color.Transparent),
            modifier = modifier,
            decorationBox = {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    repeat(length) { i ->
                        val char = value.getOrNull(i)?.toString().orEmpty()
                        val isCurrent = i == value.length ||
                                (i == length - 1 && value.length == length)
                        val borderColor = when {
                            isError -> ErrorRed
                            isCurrent -> Brand
                            else -> BoxBorder
                        }
                        val shape = RoundedCornerShape(12.dp)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clip(shape)
                                .background(BoxBg)
                                .border(1.5.dp, borderColor, shape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = char,
                                color = TextPrimary,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        )
    }
}
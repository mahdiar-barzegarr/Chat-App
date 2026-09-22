package com.example.chatapp.ui.chat.register

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val ScreenBg = Color(0xFF0D0F13)
val FieldBg = Color(0xFF161A20)
val FieldBorder = Color(0xFF232830)
val Brand = Color(0xFF35497C)
val BrandLight = Color(0xFF4C64A6)
val TextPrimary = Color(0xFFF1F3F7)
val TextLabel = Color(0xFFB4BAC6)
val TextHint = Color(0xFF6A7280)
val LinkColor = Color(0xFF9DB4F0)
val ErrorRed = Color(0xFFF0625F)

@Composable
fun MohandesiHeader() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Brand),
            contentAlignment = Alignment.Center
        ) {
            Text("M", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(12.dp))
        Text("Mohandesi", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun LabeledField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false,
    hint: String? = null,
    error: String? = null,
    trailingLabel: (@Composable () -> Unit)? = null
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, color = TextLabel, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            trailingLabel?.invoke()
        }
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(placeholder, color = TextHint, fontSize = 14.sp) },
            singleLine = true,
            isError = error != null,
            visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            shape = RoundedCornerShape(12.dp),
            colors = fieldColors(),
            modifier = Modifier.fillMaxWidth()
        )
        val below = error ?: hint
        if (below != null) {
            Spacer(Modifier.height(6.dp))
            Text(below, color = if (error != null) ErrorRed else TextHint, fontSize = 12.sp)
        }
    }
}

@Composable
fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    errorTextColor = TextPrimary,
    focusedContainerColor = FieldBg,
    unfocusedContainerColor = FieldBg,
    errorContainerColor = FieldBg,
    focusedBorderColor = BrandLight,
    unfocusedBorderColor = FieldBorder,
    errorBorderColor = ErrorRed,
    cursorColor = TextPrimary,
    errorCursorColor = ErrorRed
)
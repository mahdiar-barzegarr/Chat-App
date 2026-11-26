package com.example.chatapp.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PaintingStyle.Companion.Stroke
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ---- دقیقاً طبق mohandesi-ui.html ----
val ScreenBg = Color(0xFF0D0F13) // bg
val PanelBg = Color(0xFF12151B) // panel
val SurfaceBg = Color(0xFF171B23) // surface — اینپوت/دکمه
val Surface2Bg = Color(0xFF1D222B) // surface2 — انتخاب/بج
val HoverBg = Color(0xFF1A1F28)
val SelectedBg = Color(0xFF1B2740) // sel
val Brand = Color(0xFF33497A) // navy
val BrandLight = Color(0xFF3B5490) // navy-hi (هاور)
val FocusBorder = Color(0xFF4A6291) // رنگ حاشیه‌ی فوکوس اینپوت (جدا از navy-hi)
val LinkColor = Color(0xFF9DB3DC) // navy-t
val FieldBorder = Color(0xFF232935) // line
val Line2 = Color(0xFF2C3340) // line2
val TextPrimary = Color(0xFFE7E9EE) // tx
val TextLabel = Color(0xFF9AA2B1) // tx2
val TextHint = Color(0xFF6B7280) // tx3
val ErrorRed = Color(0xFFE0726B) // danger
val OkGreen = Color(0xFF5DB88A) // ok
val OutgoingBubble = Color(0xFF243453)

@Composable
fun MohandesiHeader() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(Brand),
            contentAlignment = Alignment.Center
        ) {
            Text("M", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(10.dp))
        Text("Mohandesi", color = TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold)
    }
}

val BadgeBg = Color(0xFF3B5288)

fun Modifier.dashedBorder(color: Color, cornerRadius: Dp, strokeWidth: Dp = 1.dp): Modifier =
    this.drawWithContent {
        drawContent()
        drawRoundRect(
            color = color,
            style = Stroke(
                width = strokeWidth.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
            ),
            cornerRadius = CornerRadius(cornerRadius.toPx())
        )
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
            placeholder = { Text(placeholder, color = TextHint, fontSize = 14.5.sp) },
            singleLine = true,
            isError = error != null,
            visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            textStyle = androidx.compose.ui.text.TextStyle(fontSize = 14.5.sp),
            shape = RoundedCornerShape(10.dp),
            colors = fieldColors(),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 42.dp)
        )
        val below = error ?: hint
        if (below != null) {
            Spacer(Modifier.height(6.dp))
            Text(below, color = if (error != null) ErrorRed else TextHint, fontSize = 12.sp)
        }
    }
}

@Composable
fun SearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder, color = TextHint, fontSize = 14.sp) },
        leadingIcon = leadingIcon?.let { icon ->
            { Icon(icon, contentDescription = null, tint = TextHint) }
        },
        singleLine = true,
        textStyle = androidx.compose.ui.text.TextStyle(fontSize = 14.sp),
        shape = RoundedCornerShape(10.dp),
        colors = fieldColors(),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 38.dp)
    )
}

@Composable
fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    errorTextColor = TextPrimary,
    focusedContainerColor = SurfaceBg,
    unfocusedContainerColor = SurfaceBg,
    errorContainerColor = SurfaceBg,
    focusedBorderColor = FocusBorder,
    unfocusedBorderColor = FieldBorder,
    errorBorderColor = ErrorRed,
    cursorColor = TextPrimary,
    errorCursorColor = ErrorRed
)

@Composable
fun AppToggle(checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    val bg by animateColorAsState(if (checked) BrandLight else Line2, label = "toggleBg")
    val thumbOffset by animateDpAsState(if (checked) 16.dp else 0.dp, label = "toggleThumb")
    Box(
        modifier = Modifier
            .size(width = 40.dp, height = 24.dp)
            .clip(RoundedCornerShape(50))
            .background(bg)
            .clickable { onCheckedChange(!checked) }
            .padding(3.dp)
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(18.dp)
                .clip(CircleShape)
                .background(if (checked) Color.White else Color(0xFFAAB2C0))
        )
    }
}

@Composable
fun AppChip(text: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(Surface2Bg)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(text, color = TextLabel, fontSize = 12.sp)
    }
}
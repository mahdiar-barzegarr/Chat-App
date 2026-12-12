package com.example.chatapp.ui.setting

import androidx.annotation.StringRes
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.chatapp.R
import kotlinx.coroutines.delay

// ---- Mohandesi design tokens ----
private val Bg = Color(0xFF0D0F13)
private val Panel = Color(0xFF12151B)
private val Surface1 = Color(0xFF171B23)
private val Surface2 = Color(0xFF1D222B)
private val Line = Color(0xFF232935)
private val Navy = Color(0xFF33497A)
private val NavyHi = Color(0xFF3B5490)
private val NavyText = Color(0xFF9DB3DC)
private val Tx = Color(0xFFE7E9EE)
private val Tx2 = Color(0xFF9AA2B1)
private val Tx3 = Color(0xFF6B7280)
private val Danger = Color(0xFFE0726B)
private val Ok = Color(0xFF5DB88A)
private val Warn = Color(0xFFE0B04B)
private val FocusRing = Color(0xFF4A6291)

@Composable
fun ChangePasswordScreen(
    onBack: () -> Unit,
    onSuccess: () -> Unit = onBack,
    viewModel: ChangePasswordViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var showSuccess by remember { mutableStateOf(false) }
    val shake = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        viewModel.events.collect { e ->
            when (e) {
                ChangePasswordEvent.Failed ->
                    for (v in listOf(-12f, 12f, -8f, 8f, -4f, 0f)) shake.animateTo(v, tween(50))
                ChangePasswordEvent.Success -> {
                    showSuccess = true
                    delay(1800)
                    onSuccess()
                }
            }
        }
    }

    var appear by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { appear = true }

    Box(
        Modifier
            .fillMaxSize()
            .background(Bg)
            .background(
                Brush.radialGradient(
                    listOf(Navy.copy(alpha = .32f), Color.Transparent),
                    radius = 900f
                )
            )
            .systemBarsPadding()
            .imePadding()
    ) {
        Column(Modifier.fillMaxSize()) {
            TopBar(onBack)

            Column(
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 24.dp)
                    .graphicsLayer { translationX = shake.value.dp.toPx() },
                verticalArrangement = Arrangement.spacedBy(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Staggered(appear, 0) { Header() }

                Staggered(appear, 1) {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .background(Panel, RoundedCornerShape(16.dp))
                            .border(1.dp, Line, RoundedCornerShape(16.dp))
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        PasswordField(
                            label = R.string.old_password,
                            icon = Icons.Default.LockOpen,
                            value = state.oldPassword,
                            onChange = viewModel::onOldChange,
                            error = state.oldError,
                            imeAction = ImeAction.Next
                        )
                        PasswordField(
                            label = R.string.new_password,
                            icon = Icons.Default.Key,
                            value = state.newPassword,
                            onChange = viewModel::onNewChange,
                            error = state.newError,
                            imeAction = ImeAction.Next
                        )
                        AnimatedVisibility(
                            visible = state.newPassword.isNotEmpty(),
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically()
                        ) { Strength(state) }

                        PasswordField(
                            label = R.string.confirm_new_password,
                            icon = Icons.Default.Lock,
                            value = state.confirmPassword,
                            onChange = viewModel::onConfirmChange,
                            error = state.confirmError,
                            imeAction = ImeAction.Done,
                            onDone = viewModel::submit
                        )
                    }
                }

                AnimatedVisibility(
                    visible = state.apiError != null,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    val msg = state.apiError
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .background(Danger.copy(alpha = .1f), RoundedCornerShape(10.dp))
                            .border(1.dp, Danger.copy(alpha = .3f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Default.ErrorOutline, null, tint = Danger, modifier = Modifier.size(18.dp))
                        Text(msg?.let { resolve(it) }.orEmpty(), color = Color(0xFFF0AAA5), fontSize = 13.sp, modifier = Modifier.weight(1f))
                    }
                }

                Staggered(appear, 2) {
                    SubmitButton(loading = state.isLoading, onClick = viewModel::submit)
                }
            }
        }

        SuccessToast(showSuccess, Modifier.align(Alignment.BottomCenter))
    }
}

@Composable
private fun resolve(m: UiMessage): String = when (m) {
    is UiMessage.Res -> if (m.arg != null) stringResource(m.id, m.arg) else stringResource(m.id)
    is UiMessage.Raw -> m.text
}

// ---------------- components ----------------

@Composable
private fun TopBar(onBack: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .height(56.dp)
            .background(Panel.copy(alpha = .9f))
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back), tint = Tx2)
        }
        Text(
            stringResource(R.string.change_password_btn),
            color = Tx, fontSize = 17.sp, fontWeight = FontWeight.SemiBold
        )
    }
    HorizontalDivider(color = Line)
}

@Composable
private fun Header() {
    val t = rememberInfiniteTransition(label = "pulse")
    val ring by t.animateFloat(
        1f, 1.35f,
        infiniteRepeatable(tween(2000, easing = FastOutSlowInEasing), RepeatMode.Restart),
        label = "ring"
    )
    val ringAlpha by t.animateFloat(
        .35f, 0f,
        infiniteRepeatable(tween(2000, easing = FastOutSlowInEasing), RepeatMode.Restart),
        label = "ringA"
    )
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        Box(Modifier.size(104.dp), contentAlignment = Alignment.Center) {
            Box(
                Modifier
                    .size(76.dp)
                    .scale(ring)
                    .background(NavyHi.copy(alpha = ringAlpha), CircleShape)
            )
            Box(
                Modifier
                    .size(76.dp)
                    .background(Brush.linearGradient(listOf(NavyHi, Navy)), RoundedCornerShape(22.dp))
                    .border(1.dp, Color(0xFF4A6291), RoundedCornerShape(22.dp)),
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Default.Lock, null, tint = Color(0xFFDBE5FA), modifier = Modifier.size(34.dp)) }
        }
        Spacer(Modifier.height(12.dp))
        Text(
            stringResource(R.string.change_password_header),
            color = Tx, fontSize = 22.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(6.dp))
        Text(
            stringResource(R.string.change_password_subtitle),
            color = Tx2, fontSize = 14.sp, textAlign = TextAlign.Center, lineHeight = 21.sp,
            modifier = Modifier.padding(horizontal = 12.dp)
        )
    }
}

@Composable
private fun PasswordField(
    @StringRes label: Int,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    onChange: (String) -> Unit,
    @StringRes error: Int? = null,
    imeAction: ImeAction,
    onDone: () -> Unit = {}
) {
    var visible by remember { mutableStateOf(false) }
    var focused by remember { mutableStateOf(false) }

    val border by animateColorAsState(
        when {
            error != null -> Danger
            focused -> FocusRing
            else -> Line
        }, tween(200), label = "border"
    )
    val iconTint by animateColorAsState(
        when {
            error != null -> Danger
            focused -> NavyText
            else -> Tx3
        }, tween(200), label = "tint"
    )

    Column(
        Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            stringResource(label), color = Tx2, fontSize = 13.sp,
            modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Start
        )
        OutlinedTextField(
            value = value,
            onValueChange = onChange,
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { focused = it.isFocused },
            shape = RoundedCornerShape(12.dp),
            textStyle = TextStyle(
                color = Tx, fontSize = 15.sp,
                textDirection = TextDirection.Ltr, textAlign = TextAlign.Start
            ),
            placeholder = {
                Text(
                    "********", color = Tx3,
                    style = TextStyle(textDirection = TextDirection.Ltr)
                )
            },
            leadingIcon = { Icon(icon, null, tint = iconTint, modifier = Modifier.size(20.dp)) },
            visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = imeAction),
            keyboardActions = KeyboardActions(onDone = { onDone() }),
            trailingIcon = {
                IconButton(onClick = { visible = !visible }) {
                    Crossfade(visible, label = "eye") { v ->
                        Icon(
                            if (v) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            stringResource(if (v) R.string.hide_password else R.string.show_password),
                            tint = Tx3
                        )
                    }
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Surface1,
                unfocusedContainerColor = Surface1,
                errorContainerColor = Surface1,
                focusedBorderColor = border,
                unfocusedBorderColor = border,
                errorBorderColor = Danger,
                cursorColor = NavyText,
                errorCursorColor = Danger
            ),
            isError = error != null
        )
        AnimatedVisibility(
            visible = error != null,
            enter = fadeIn() + slideInVertically { -it / 2 } + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            // آخرین مقدار خطا هنگام خروج هم نمایش داده شود
            val last = remember { mutableIntStateOf(error ?: 0) }
            if (error != null) last.intValue = error
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Default.ErrorOutline, null, tint = Danger, modifier = Modifier.size(14.dp))
                if (last.intValue != 0) Text(stringResource(last.intValue), color = Danger, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun Strength(s: ChangePasswordUiState) {
    val labels = listOf(R.string.strength_0, R.string.strength_1, R.string.strength_2, R.string.strength_3, R.string.strength_4)
    val colors = listOf(Danger, Danger, Warn, Ok, Ok)
    val color by animateColorAsState(colors[s.strength], label = "sc")

    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            repeat(4) { i ->
                val fill by animateFloatAsState(if (i < s.strength) 1f else 0f, tween(350), label = "f$i")
                Box(
                    Modifier
                        .weight(1f)
                        .height(4.dp)
                        .background(Surface2, RoundedCornerShape(2.dp))
                ) {
                    // در RTL خودکار از راست پر می‌شود
                    Box(
                        Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(fill)
                            .background(color, RoundedCornerShape(2.dp))
                    )
                }
            }
        }
        Text(
            stringResource(R.string.password_strength, stringResource(labels[s.strength])),
            color = color, fontSize = 12.sp, fontWeight = FontWeight.Medium
        )
        Requirement(R.string.req_length, s.hasLength)
        Requirement(R.string.req_case, s.hasCase)
        Requirement(R.string.req_digit, s.hasDigit)
        Requirement(R.string.req_symbol, s.hasSymbol)
    }
}

@Composable
private fun Requirement(@StringRes text: Int, met: Boolean) {
    val c by animateColorAsState(if (met) Ok else Tx3, tween(250), label = "rc")
    val sc by animateFloatAsState(if (met) 1f else .85f, spring(dampingRatio = .4f), label = "rs")
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(
            if (met) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
            null, tint = c, modifier = Modifier.size(16.dp).scale(sc)
        )
        Text(stringResource(text), color = if (met) Tx else Tx3, fontSize = 12.5.sp)
    }
}

@Composable
private fun SubmitButton(loading: Boolean, onClick: () -> Unit) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val sc by animateFloatAsState(if (pressed) .97f else 1f, spring(stiffness = Spring.StiffnessMedium), label = "press")

    Button(
        onClick = onClick,
        enabled = !loading,
        interactionSource = source,
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .scale(sc),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Navy,
            contentColor = Color.White,
            disabledContainerColor = NavyHi.copy(alpha = .7f),
            disabledContentColor = Color.White
        ),
        border = BorderStroke(1.dp, Color(0xFF3F5A94))
    ) {
        AnimatedContent(loading, label = "btn") { isLoading ->
            if (isLoading) CircularProgressIndicator(Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
            else Text(stringResource(R.string.change_password_btn), fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
        }
    }
}

@Composable
private fun SuccessToast(visible: Boolean, modifier: Modifier = Modifier) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier.padding(bottom = 32.dp, start = 20.dp, end = 20.dp),
        enter = slideInVertically(spring(dampingRatio = .65f)) { it } + fadeIn(),
        exit = slideOutVertically { it } + fadeOut()
    ) {
        Row(
            Modifier
                .background(Color(0xFF232A38), RoundedCornerShape(12.dp))
                .border(1.dp, Color(0xFF2C3340), RoundedCornerShape(12.dp))
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(Icons.Default.CheckCircle, null, tint = Ok, modifier = Modifier.size(20.dp))
            Text(stringResource(R.string.password_changed_success), color = Tx, fontSize = 14.sp)
        }
    }
}

@Composable
private fun Staggered(visible: Boolean, index: Int, content: @Composable () -> Unit) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(450, delayMillis = index * 100)) +
                slideInVertically(tween(450, delayMillis = index * 100, easing = FastOutSlowInEasing)) { it / 6 }
    ) { content() }
}
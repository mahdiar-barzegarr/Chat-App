package com.example.chatapp.ui.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.chatapp.navigation.Routes
import com.example.chatapp.ui.components.Brand
import com.example.chatapp.ui.components.LinkColor
import com.example.chatapp.ui.components.ScreenBg
import com.example.chatapp.ui.components.TextLabel
import com.example.chatapp.ui.components.TextPrimary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val MIN_SPLASH_MS = 2200L



@Composable
fun SplashScreen(
    navController: NavController,
    viewModel: SplashViewModel = hiltViewModel()
) {
    val dest by viewModel.destination.collectAsStateWithLifecycle()
    var minTimeDone by remember { mutableStateOf(false) }

    val isConnected by viewModel.isConnected.collectAsState()


    LaunchedEffect(Unit) {
        delay(MIN_SPLASH_MS)
        minTimeDone = true
    }

    LaunchedEffect(dest, minTimeDone) {
        val d = dest
        if (d != null && minTimeDone) {
            navController.navigate(d) {
                popUpTo(Routes.SPLASH) { inclusive = true }
            }
        }
    }


    val logoScale = remember { Animatable(0.4f) }
    val logoAlpha = remember { Animatable(0f) }
    val titleAlpha = remember { Animatable(0f) }
    val titleOffset = remember { Animatable(24f) }
    val tagAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch { logoAlpha.animateTo(1f, tween(500)) }
        launch {
            logoScale.animateTo(
                1f,
                spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)
            )
        }
        delay(450)
        launch { titleAlpha.animateTo(1f, tween(500)) }
        launch { titleOffset.animateTo(0f, tween(500, easing = FastOutSlowInEasing)) }
        delay(350)
        tagAlpha.animateTo(1f, tween(600))
    }


    val infinite = rememberInfiniteTransition(label = "splash")
    val ring1 by infinite.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2200, easing = LinearEasing)),
        label = "ring1"
    )
    val ring2 by infinite.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(2200, easing = LinearEasing),
            initialStartOffset = StartOffset(1100)
        ),
        label = "ring2"
    )
    val glow by infinite.animateFloat(
        initialValue = 0.7f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1800), RepeatMode.Reverse),
        label = "glow"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenBg),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(360.dp)
                .scale(glow)
                .alpha(logoAlpha.value)
                .background(
                    Brush.radialGradient(
                        listOf(Brand.copy(alpha = 0.28f), Color.Transparent)
                    ),
                    CircleShape
                )
        )

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(180.dp)) {
                PulseRing(progress = ring1, alpha = logoAlpha.value)
                PulseRing(progress = ring2, alpha = logoAlpha.value)

                Box(
                    modifier = Modifier
                        .size(92.dp)
                        .graphicsLayer {
                            scaleX = logoScale.value
                            scaleY = logoScale.value
                            alpha = logoAlpha.value
                        }
                        .clip(RoundedCornerShape(26.dp))
                        .background(Brush.linearGradient(listOf(Brand, LinkColor))),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "M",
                        color = TextPrimary,
                        fontSize = 46.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            Text(
                "Mohandesi",
                color = TextPrimary,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                modifier = Modifier
                    .alpha(titleAlpha.value)
                    .graphicsLayer { translationY = titleOffset.value }
            )

            Spacer(Modifier.height(8.dp))

            Text(
                "Chat with your people",
                color = TextLabel,
                fontSize = 14.sp,
                modifier = Modifier.alpha(tagAlpha.value)
            )
        }

        val bottomModifier = Modifier
            .align(Alignment.BottomCenter)
            .navigationBarsPadding()
            .padding(bottom = 56.dp)

        if (isConnected == false) {
            Column(
                modifier = bottomModifier,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("اتصال اینترنت برقرار نیست", color = TextLabel, fontSize = 14.sp)
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = { viewModel.checkInternet() },
                    colors = ButtonDefaults.buttonColors(containerColor = Brand)
                ) {
                    Text("تلاش مجدد", color = TextPrimary)
                }
            }
        } else {
            LoadingDots(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 56.dp)
                    .alpha(tagAlpha.value)
            )
        }


    }
}

@Composable
private fun PulseRing(progress: Float, alpha: Float) {
    Box(
        modifier = Modifier
            .size(92.dp)
            .graphicsLayer {
                val s = 1f + progress * 0.9f
                scaleX = s
                scaleY = s
                this.alpha = (1f - progress) * 0.35f * alpha
            }
            .background(Brand.copy(alpha = 0.5f), RoundedCornerShape(26.dp))
    )
}

@Composable
private fun LoadingDots(modifier: Modifier = Modifier) {
    val infinite = rememberInfiniteTransition(label = "dots")
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(3) { i ->
            val a by infinite.animateFloat(
                initialValue = 0.25f, targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    tween(600),
                    RepeatMode.Reverse,
                    initialStartOffset = StartOffset(i * 180)
                ),
                label = "dot$i"
            )
            Box(
                Modifier
                    .size(8.dp)
                    .scale(0.7f + a * 0.5f)
                    .alpha(a)
                    .background(LinkColor, CircleShape)
            )
        }
    }
}
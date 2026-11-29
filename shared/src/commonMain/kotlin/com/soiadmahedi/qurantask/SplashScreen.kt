package com.soiadmahedi.qurantask

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.coerceIn
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import qurantask.shared.generated.resources.Res
import qurantask.shared.generated.resources.img_brand_soiadmahedi_black
import qurantask.shared.generated.resources.img_brand_soiadmahedi_white
import qurantask.shared.generated.resources.splash_appicon_qurantask

@Composable
fun SplashScreen(
    isDarkTheme: Boolean,
    onSplashFinished: () -> Unit,
) {
    val contentAlpha = remember { Animatable(0f) }
    val contentScale = remember { Animatable(0.9f) }
    val brandAlpha = remember { Animatable(0f) }

    // Ambient background animation (smooth pulse and subtle floating orbs)
    val infiniteTransition = rememberInfiniteTransition(label = "SplashBackground")

    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "PulseHalo",
    )

    val floatAnim1 by infiniteTransition.animateFloat(
        initialValue = -30f,
        targetValue = 30f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "Orb1",
    )

    val floatAnim2 by infiniteTransition.animateFloat(
        initialValue = 30f,
        targetValue = -30f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "Orb2",
    )

    LaunchedEffect(Unit) {
        // Smooth entrance animation for App icon and name
        launch {
            contentAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
            )
        }
        launch {
            contentScale.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
            )
        }
        // Smooth entrance for bottom brand logo
        launch {
            delay(250.milliseconds)
            brandAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing),
            )
        }

        // Display time before smooth transition to main screen
        delay(2000.milliseconds)
        onSplashFinished()
    }

    val brandLogo = if (isDarkTheme) {
        Res.drawable.img_brand_soiadmahedi_white
    } else {
        Res.drawable.img_brand_soiadmahedi_black
    }

    val primaryGlow = if (isDarkTheme) Color(0xFF10B981) else Color(0xFF059669)
    val accentGlow = if (isDarkTheme) Color(0xFF0D9488) else Color(0xFF34D399)

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding(),
    ) {
        val screenWidth = maxWidth
        val screenHeight = maxHeight
        val isWideLayout = screenWidth >= 480.dp

        // Fully responsive sizing calculated from window dimensions
        val iconSize = (minOf(screenWidth * 0.22f, screenHeight * 0.25f)).coerceIn(64.dp, 120.dp)
        val titleFontSize = (minOf(screenWidth * 0.065f, screenHeight * 0.075f).value).coerceIn(22f, 42f).sp
        val brandHeight = (screenHeight * 0.085f).coerceIn(36.dp, 64.dp)
        val brandBottomPadding = (screenHeight * 0.045f).coerceIn(16.dp, 40.dp)
        val spacingBetweenIconAndText = (screenWidth * 0.035f).coerceIn(16.dp, 32.dp)

        // Subtle ambient animated background
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height
            val minDimension = minOf(width, height)
            val center = Offset(width / 2f, height / 2f)

            // 1. Center pulsing halo around app icon / logo
            val centerRadius = (minDimension * 0.35f) * pulseScale
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        primaryGlow.copy(alpha = if (isDarkTheme) 0.18f else 0.10f),
                        primaryGlow.copy(alpha = if (isDarkTheme) 0.06f else 0.03f),
                        Color.Transparent,
                    ),
                    center = center,
                    radius = centerRadius,
                ),
                radius = centerRadius,
                center = center,
            )

            // 2. Soft top-left floating ambient aura
            val orb1Radius = minDimension * 0.45f
            val orb1Center = Offset((width * 0.25f) + floatAnim1, (height * 0.25f) + floatAnim2)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        accentGlow.copy(alpha = if (isDarkTheme) 0.12f else 0.06f),
                        Color.Transparent,
                    ),
                    center = orb1Center,
                    radius = orb1Radius,
                ),
                radius = orb1Radius,
                center = orb1Center,
            )

            // 3. Soft bottom-right floating ambient aura
            val orb2Radius = minDimension * 0.48f
            val orb2Center = Offset((width * 0.75f) + floatAnim2, (height * 0.75f) + floatAnim1)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        primaryGlow.copy(alpha = if (isDarkTheme) 0.10f else 0.05f),
                        Color.Transparent,
                    ),
                    center = orb2Center,
                    radius = orb2Radius,
                ),
                radius = orb2Radius,
                center = orb2Center,
            )
        }

        // Center: App Icon on LEFT and "QURAN TASK" on RIGHT (on desktop/wide screens)
        if (isWideLayout) {
            Row(
                modifier = Modifier
                    .align(Alignment.Center)
                    .scale(contentScale.value)
                    .alpha(contentAlpha.value)
                    .padding(horizontal = 24.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Image(
                    painter = painterResource(Res.drawable.splash_appicon_qurantask),
                    contentDescription = "Quran Task App Icon",
                    modifier = Modifier.size(iconSize),
                )
                Spacer(modifier = Modifier.width(spacingBetweenIconAndText))
                Text(
                    text = "QURAN TASK",
                    fontSize = titleFontSize,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Start,
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .scale(contentScale.value)
                    .alpha(contentAlpha.value)
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Image(
                    painter = painterResource(Res.drawable.splash_appicon_qurantask),
                    contentDescription = "Quran Task App Icon",
                    modifier = Modifier.size(iconSize),
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "QURAN TASK",
                    fontSize = titleFontSize,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center,
                )
            }
        }

        // Bottom: Brand Logo only (fully responsive)
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = brandBottomPadding)
                .alpha(brandAlpha.value),
        ) {
            Image(
                painter = painterResource(brandLogo),
                contentDescription = "Soiad Mahedi Brand",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .height(brandHeight)
                    .widthIn(max = screenWidth * 0.7f),
            )
        }
    }
}

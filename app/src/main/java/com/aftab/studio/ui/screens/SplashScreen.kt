package com.aftab.studio.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aftab.studio.ui.components.StudioCrestEmblem
import com.aftab.studio.ui.theme.StudioColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val crestScale = remember { Animatable(0.76f) }
    val crestAlpha = remember { Animatable(0f) }
    val titleAlpha = remember { Animatable(0f) }
    val subtitleAlpha = remember { Animatable(0f) }

    val pulseTransition = rememberInfiniteTransition(label = "crestPulse")
    val glowAlpha by pulseTransition.animateFloat(
        initialValue = 0.22f,
        targetValue = 0.55f,
        animationSpec = infiniteRepeatable(
            animation = tween(1300, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow"
    )

    LaunchedEffect(Unit) {
        launch {
            crestAlpha.animateTo(1f, tween(650, easing = FastOutSlowInEasing))
        }
        launch {
            crestScale.animateTo(1f, tween(800, easing = FastOutSlowInEasing))
        }
        delay(260)
        launch {
            titleAlpha.animateTo(1f, tween(550))
        }
        delay(200)
        launch {
            subtitleAlpha.animateTo(1f, tween(550))
        }
        delay(1150)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        StudioColors.DeepPanel,
                        StudioColors.CosmicObsidian
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(32.dp)
        ) {
            StudioCrestEmblem(
                size = 136.dp,
                glowAlpha = glowAlpha,
                modifier = Modifier
                    .scale(crestScale.value)
                    .alpha(crestAlpha.value)
            )

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "AK STUDIO",
                style = MaterialTheme.typography.displaySmall.copy(
                    letterSpacing = 5.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = StudioColors.BurnishedGold,
                modifier = Modifier.alpha(titleAlpha.value)
            )

            Spacer(modifier = Modifier.height(10.dp))

            HorizontalDivider(
                modifier = Modifier
                    .width(72.dp)
                    .alpha(subtitleAlpha.value),
                thickness = 1.dp,
                color = StudioColors.Copper.copy(alpha = 0.7f)
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "PRIVATE FOUNDER DESK",
                style = MaterialTheme.typography.labelMedium.copy(
                    letterSpacing = 3.2.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = StudioColors.MutedInk,
                modifier = Modifier.alpha(subtitleAlpha.value)
            )
        }
    }
}

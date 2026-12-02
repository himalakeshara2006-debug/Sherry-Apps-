package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.KandyanFiligreeDivider
import com.example.ui.theme.CeremonialCrimsonContainer
import com.example.ui.theme.IvoryInk
import com.example.ui.theme.KandyanGold
import com.example.ui.theme.KandyanGoldBright
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.SinhalaTopicFontFamily
import com.example.ui.theme.WarmSandInk
import kotlinx.coroutines.delay

@Composable
fun SplashOverlay(
    onFinished: () -> Unit
) {
    val scale = remember { Animatable(0.76f) }
    val alpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        alpha.animateTo(1f, animationSpec = tween(550, easing = FastOutSlowInEasing))
        scale.animateTo(1f, animationSpec = tween(650, easing = FastOutSlowInEasing))
        delay(950L)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        CeremonialCrimsonContainer.copy(alpha = 0.55f),
                        ObsidianBlack
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Traditional Kandyan lotus halo rings drawn on Canvas
        Canvas(modifier = Modifier.size(280.dp).alpha(alpha.value)) {
            val center = Offset(size.width / 2f, size.height / 2f)
            drawCircle(
                color = KandyanGold.copy(alpha = 0.25f),
                radius = size.minDimension * 0.46f,
                center = center,
                style = Stroke(width = 1.5.dp.toPx())
            )
            drawCircle(
                color = KandyanGold.copy(alpha = 0.45f),
                radius = size.minDimension * 0.38f,
                center = center,
                style = Stroke(width = 1.dp.toPx())
            )
        }

        Column(
            modifier = Modifier
                .padding(horizontal = 32.dp)
                .scale(scale.value)
                .alpha(alpha.value),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                shape = CircleShape,
                color = ObsidianCard,
                border = BorderStroke(2.dp, KandyanGoldBright),
                modifier = Modifier.size(124.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_jahuta_emblem),
                    contentDescription = "JAHUTA Emblem",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                )
            }

            Spacer(Modifier.height(22.dp))

            Text(
                text = "JAHUTA",
                style = MaterialTheme.typography.displayLarge,
                color = KandyanGoldBright
            )
            Text(
                text = "ජහුටා ගීත නාට්‍ය කලාව",
                style = MaterialTheme.typography.titleMedium.copy(fontFamily = SinhalaTopicFontFamily),
                color = IvoryInk,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(12.dp))
            KandyanFiligreeDivider(modifier = Modifier.padding(horizontal = 36.dp))
            Spacer(Modifier.height(10.dp))

            Text(
                text = "Sri Lankan Traditional Geetha Natya Heritage",
                style = MaterialTheme.typography.bodySmall,
                color = WarmSandInk,
                textAlign = TextAlign.Center
            )
        }
    }
}

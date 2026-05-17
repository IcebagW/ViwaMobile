package com.viwa.mobile.ui.screens.welcome

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.InfiniteRepeatableSpec
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.viwa.mobile.ui.theme.LobsterFont
import kotlin.math.sin

@Composable
fun WelcomeScreen(onEnter: () -> Unit) {
    val context = LocalContext.current
    val player = remember { ExoPlayer.Builder(context).build() }

    val videoResourceId = context.resources.getIdentifier("welcome_bg", "raw", context.packageName)

    var showLogo by remember { mutableStateOf(false) }
    var showButton by remember { mutableStateOf(false) }

    LaunchedEffect(videoResourceId) {
        if (videoResourceId != 0) {
            val uri = "android.resource://${context.packageName}/$videoResourceId"
            player.setMediaItem(MediaItem.fromUri(uri))
            player.repeatMode = androidx.media3.common.Player.REPEAT_MODE_ALL
            player.playWhenReady = true
            player.prepare()
        }
        showLogo = true
        showButton = true
    }

    DisposableEffect(Unit) {
        onDispose { player.release() }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Video or gradient background
        if (videoResourceId != 0) {
            AndroidView(
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        this.player = player
                        useController = false
                        resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFFFF8BA7),
                                Color(0xFFFFC6D0),
                                Color(0xFFFEF9F9)
                            )
                        )
                    )
            )
        }

        // Dark overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.35f))
        )

        // Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.weight(0.6f))

            // Logo
            AnimatedVisibility(
                visible = showLogo,
                enter = fadeIn(animationSpec = tween(800))
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Viwa",
                        fontFamily = LobsterFont,
                        fontSize = 64.sp,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "记录属于我们的每一天",
                        fontSize = 16.sp,
                        color = Color.White.copy(alpha = 0.85f),
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(48.dp))

            // Button with sound wave
            AnimatedVisibility(
                visible = showButton,
                enter = fadeIn(animationSpec = tween(600, delayMillis = 400)) +
                        slideInVertically(
                            animationSpec = tween(600, delayMillis = 400),
                            initialOffsetY = { it / 2 }
                        )
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    // Sound wave bars above button
                    SoundWaveBars(
                        barCount = 9,
                        barWidth = 4.dp,
                        maxHeight = 32.dp,
                        color = Color.White.copy(alpha = 0.6f)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    // Button card
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White.copy(alpha = 0.15f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(0.5.dp, Color.White.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
                    ) {
                        Button(
                            onClick = onEnter,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp)
                                .height(52.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFFF8BA7)
                            )
                        ) {
                            Text(
                                text = "💕  一起开启",
                                fontSize = 17.sp,
                                color = Color.White
                            )
                        }
                    }

                    // Sound wave bars below button
                    Spacer(modifier = Modifier.height(8.dp))
                    SoundWaveBars(
                        barCount = 9,
                        barWidth = 4.dp,
                        maxHeight = 28.dp,
                        color = Color.White.copy(alpha = 0.5f)
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1.0f))

            // Bottom tagline
            AnimatedVisibility(
                visible = showButton,
                enter = fadeIn(animationSpec = tween(600, delayMillis = 800))
            ) {
                Text(
                    text = "属于我们的每一天都值得珍藏",
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.5f),
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(36.dp))
        }
    }
}

@Composable
private fun SoundWaveBars(
    barCount: Int,
    barWidth: androidx.compose.ui.unit.Dp,
    maxHeight: androidx.compose.ui.unit.Dp,
    color: Color
) {
    val transition = rememberInfiniteTransition(label = "wave")

    // Each bar has a slightly different phase offset for wave effect
    val barAnimations = (0 until barCount).map { index ->
        transition.animateFloat(
            initialValue = 0.2f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = 600 + index * 40,
                    delayMillis = index * 60
                ),
                repeatMode = RepeatMode.Reverse
            ),
            label = "bar_$index"
        )
    }

    Row(
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.Bottom,
        modifier = androidx.compose.ui.Modifier.height(maxHeight)
    ) {
        barAnimations.forEachIndexed { index, anim ->
            val value = anim.value
            // Use sin to get a smooth wave shape across bars
            val phase = index.toFloat() / barCount * 2 * 3.14159f
            val adjustedValue = (value + sin(phase).toFloat().coerceIn(0f, 1f)) / 2f
            val barHeight = maxHeight * adjustedValue.coerceIn(0.1f, 1f)

            androidx.compose.foundation.Canvas(
                modifier = Modifier
                    .width(barWidth)
                    .padding(horizontal = 1.5.dp)
                    .height(maxHeight)
            ) {
                drawRoundRect(
                    color = color,
                    topLeft = androidx.compose.ui.geometry.Offset(
                        0f,
                        size.height * (1f - adjustedValue.coerceIn(0.1f, 1f))
                    ),
                    size = androidx.compose.ui.geometry.Size(size.width, barHeight.toPx()),
                    cornerRadius = CornerRadius(barWidth.toPx() / 2f)
                )
            }
        }
    }
}

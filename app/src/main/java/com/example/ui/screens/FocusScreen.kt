package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.MainViewModel
import com.example.ui.theme.LavenderPrimaryDark
import kotlinx.coroutines.delay
import kotlin.math.sin

@Composable
fun FocusScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val remainingSeconds by viewModel.timerRemainingSeconds.collectAsState()
    val isRunning by viewModel.timerRunning.collectAsState()
    val isBreak by viewModel.isBreak.collectAsState()
    val currentFocusTask by viewModel.focusTaskTitle.collectAsState()

    // Sound Selector state
    var selectedSound by remember { mutableStateOf("AMOLED Silence") }
    val sounds = listOf("AMOLED Silence", "Rain on Leaves", "Zen Forest River", "Deep Alpha Focus", "Ocean Dream", "Camp Fire")
    val focusSoundVolume by viewModel.focusSoundVolume.collectAsState()

    // Control background procedural synthesis
    LaunchedEffect(isRunning, selectedSound, focusSoundVolume) {
        if (isRunning) {
            com.example.ui.util.VeloraAudioEngine.startGenerating(selectedSound, focusSoundVolume)
        } else {
            com.example.ui.util.VeloraAudioEngine.stop()
        }
    }

    // Safely stop playback when navigating away
    DisposableEffect(Unit) {
        onDispose {
            com.example.ui.util.VeloraAudioEngine.stop()
        }
    }

    // Breathing pulse scale animation
    val infiniteTransition = rememberInfiniteTransition(label = "pulse_呼吸")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = if (isRunning) 1.0f else 1.02f,
        targetValue = if (isRunning) 1.15f else 1.02f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    // Sine wave line animating coordinates
    val phaseState = remember { mutableStateOf(0f) }
    LaunchedEffect(isRunning) {
        if (isRunning) {
            while (true) {
                phaseState.value = (phaseState.value + 0.1f) % (2 * Math.PI.toFloat())
                delay(30L)
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("focus_screen"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            // FOCUS HEADER INSCRIPTION
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = if (isBreak) "Rest & Reconnect" else "Deep Focus Room",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = if (isBreak) "Breathing is production." else "Do one thing perfectly now.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.outline
                )
            }

            // PULSING CIRCULAR GLASS CARD
            Box(
                modifier = Modifier
                    .size(240.dp)
                    .scale(pulseScale)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.02f)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                // Outer circle border drawing
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        color = LavenderPrimaryDark.copy(alpha = 0.3f),
                        radius = size.minDimension / 2 - 8f,
                        style = Stroke(width = 2f)
                    )
                }

                // Center Countdown Clock
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    val minutes = remainingSeconds / 60
                    val seconds = remainingSeconds % 60
                    val formattedTime = String.format("%02d:%02d", minutes, seconds)
                    
                    Text(
                        text = formattedTime,
                        fontSize = 46.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = currentFocusTask,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.outline,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }

            // AMBIENT WAVE AUDIO CANVAS PROGRESS BAR
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.3f)),
                contentAlignment = Alignment.Center
            ) {
                val animatedWaveColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val width = size.width
                    val height = size.height
                    val points = 30
                    val step = width / points
                    val path = androidx.compose.ui.graphics.Path()

                    path.moveTo(0f, height / 2)
                    for (i in 0..points) {
                        val x = i * step
                        val isAmplituded = if (isRunning) 15f else 2f
                        val y = (height / 2) + sin(i * 0.4 + phaseState.value) * isAmplituded
                        path.lineTo(x, y.toFloat())
                    }

                    drawPath(
                        path = path,
                        color = animatedWaveColor,
                        style = Stroke(width = 3f)
                    )
                }

                Text(
                    text = "🔊 Streaming Soft ${selectedSound}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 4.dp)
                )
            }

            // TIMERS CONTROLLERS (PILL CONTROL ROW)
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Reset Button
                IconButton(
                    onClick = { viewModel.resetTimer() },
                    modifier = Modifier
                        .size(48.dp)
                        .background(MaterialTheme.colorScheme.surface, CircleShape)
                        .clip(CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Reset timer",
                        tint = MaterialTheme.colorScheme.outline
                    )
                }

                // Play / Pause Button
                Button(
                    onClick = { viewModel.toggleTimer() },
                    modifier = Modifier
                        .height(56.dp)
                        .width(130.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    ),
                    shape = RoundedCornerShape(28.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = "Play toggle"
                        )
                        Text(if (isRunning) "Pause" else "Focus")
                    }
                }

                // Skip Button
                IconButton(
                    onClick = { viewModel.resetTimer() }, // Skipping can trigger standard phase shift simple refresh
                    modifier = Modifier
                        .size(48.dp)
                        .background(MaterialTheme.colorScheme.surface, CircleShape)
                        .clip(CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.SkipNext,
                        contentDescription = "Skip timer phase"
                    )
                }
            }

            // SOUND SELECTION SYSTEM Row
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    "Ambient Calming Soundscapes",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(sounds) { sound ->
                        val isSelected = selectedSound == sound
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                                    else MaterialTheme.colorScheme.surface.copy(alpha = 0.4f)
                                )
                                .clickable { selectedSound = sound }
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = when (sound) {
                                        "Rain on Leaves" -> "🍂"
                                        "Zen Forest River" -> "🏞️"
                                        "Deep Alpha Focus" -> "🧠"
                                        "Ocean Dream" -> "🌊"
                                        "Camp Fire" -> "🔥"
                                        else -> "🔇"
                                    },
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = sound,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

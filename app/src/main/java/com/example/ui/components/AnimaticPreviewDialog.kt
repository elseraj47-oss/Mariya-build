package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.MovieCreation
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.SkipNext
import androidx.compose.material.icons.outlined.SkipPrevious
import androidx.compose.material.icons.outlined.VolumeOff
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.core.StudioVoiceReader
import com.example.data.model.SceneItem
import com.example.ui.theme.CinemaPurple
import com.example.ui.theme.DevanagariFontFamily
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.MonoFontFamily
import kotlinx.coroutines.delay
import java.io.File

@Composable
fun AnimaticPreviewDialog(
    projectTitle: String,
    languageDisplayName: String,
    scenes: List<SceneItem>,
    voiceReader: StudioVoiceReader,
    onDismiss: () -> Unit
) {
    if (scenes.isEmpty()) return

    var currentIndex by remember { mutableIntStateOf(0) }
    var isPlaying by remember { mutableStateOf(true) }
    var voiceEnabled by remember { mutableStateOf(true) }
    var sceneProgress by remember { mutableFloatStateOf(0f) }

    val currentScene = scenes[currentIndex.coerceIn(0, scenes.lastIndex)]
    val sceneDurationSeconds = remember(currentScene.duration) {
        currentScene.duration.filter(Char::isDigit).toIntOrNull()?.coerceIn(3, 30) ?: 8
    }

    DisposableEffect(Unit) {
        onDispose { voiceReader.stop() }
    }

    LaunchedEffect(currentIndex, isPlaying, voiceEnabled) {
        if (!isPlaying) {
            voiceReader.stop()
            return@LaunchedEffect
        }
        sceneProgress = 0f
        if (voiceEnabled && currentScene.dialogue.isNotBlank()) {
            voiceReader.speakSingle(
                lineId = currentScene.id,
                text = currentScene.dialogue,
                languageDisplayName = languageDisplayName
            )
        }
        val totalMs = sceneDurationSeconds * 1000L
        val stepMs = 100L
        var elapsed = 0L
        while (elapsed < totalMs && isPlaying) {
            delay(stepMs)
            elapsed += stepMs
            sceneProgress = (elapsed.toFloat() / totalMs).coerceIn(0f, 1f)
        }
        if (isPlaying) {
            if (currentIndex < scenes.lastIndex) {
                currentIndex += 1
            } else {
                isPlaying = false
                sceneProgress = 1f
            }
        }
    }

    Dialog(
        onDismissRequest = {
            voiceReader.stop()
            onDismiss()
        },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xF506060A))
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "BUILT-IN ANIMATIC PLAYER",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = ElectricBlue
                        )
                        Text(
                            text = projectTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row {
                        IconButton(onClick = {
                            voiceEnabled = !voiceEnabled
                            if (!voiceEnabled) voiceReader.stop()
                        }) {
                            Icon(
                                imageVector = if (voiceEnabled) Icons.Outlined.VolumeUp else Icons.Outlined.VolumeOff,
                                contentDescription = if (voiceEnabled) "Mute voice reader" else "Enable voice reader",
                                tint = Color.White
                            )
                        }
                        IconButton(onClick = {
                            voiceReader.stop()
                            onDismiss()
                        }) {
                            Icon(Icons.Outlined.Close, contentDescription = "Close player", tint = Color.White)
                        }
                    }
                }

                // Storyboard Timeline Strip
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    scenes.forEachIndexed { idx, _ ->
                        val prog = when {
                            idx < currentIndex -> 1f
                            idx == currentIndex -> sceneProgress
                            else -> 0f
                        }
                        LinearProgressIndicator(
                            progress = { prog },
                            modifier = Modifier.weight(1f).height(4.dp).clip(RoundedCornerShape(99.dp)),
                            color = if (idx == currentIndex) ElectricBlue else CinemaPurple,
                            trackColor = Color.White.copy(alpha = 0.18f)
                        )
                    }
                }

                // Main Cinematic Viewport
                AnimatedContent(
                    targetState = currentScene,
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    label = "AnimaticScene"
                ) { scene ->
                    val frameFile = remember(scene.storyboardImagePath) {
                        scene.storyboardImagePath.takeIf { it.isNotBlank() }?.let(::File)?.takeIf { it.exists() }
                    }
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = Color(0xFF0E0E18),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            if (frameFile != null) {
                                AsyncImage(
                                    model = frameFile,
                                    contentDescription = "Storyboard frame for scene ${scene.sceneNumber}",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(
                                                    CinemaPurple.copy(alpha = 0.25f),
                                                    Color(0xFF0D0D17),
                                                    ElectricBlue.copy(alpha = 0.18f)
                                                )
                                            )
                                        )
                                        .padding(24.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.MovieCreation,
                                            contentDescription = null,
                                            tint = ElectricBlue.copy(alpha = 0.7f),
                                            modifier = Modifier.size(44.dp)
                                        )
                                        Text(
                                            text = scene.environment.ifBlank { scene.atmosphere },
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = Color(0xFFE2E8F0),
                                            textAlign = TextAlign.Center
                                        )
                                        Text(
                                            text = "${scene.cameraAngle} • ${scene.cameraMovement}",
                                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
                                            color = ElectricBlue,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }

                            // Dark bottom subtitle gradient
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .align(Alignment.BottomCenter)
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color.Transparent, Color(0xDD06060A), Color(0xF506060A))
                                        )
                                    )
                                    .padding(20.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(99.dp),
                                            color = CinemaPurple.copy(alpha = 0.35f)
                                        ) {
                                            Text(
                                                text = "SCENE ${scene.sceneNumber} / ${scenes.size} • ${scene.duration}",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                        if (scene.soundEffects.isNotBlank()) {
                                            Text(
                                                text = "SFX: ${scene.soundEffects}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color(0xFFFCD34D),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    Text(
                                        text = scene.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White
                                    )
                                    if (scene.dialogue.isNotBlank()) {
                                        Text(
                                            text = scene.dialogue,
                                            style = MaterialTheme.typography.bodyLarge.copy(
                                                fontFamily = DevanagariFontFamily,
                                                fontWeight = FontWeight.Medium
                                            ),
                                            color = Color(0xFFF8FAFC)
                                        )
                                    }
                                    if (scene.characterActions.isNotBlank()) {
                                        Text(
                                            text = scene.characterActions,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color(0xFF94A3B8),
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Transport Controls
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    IconButton(
                        onClick = {
                            if (currentIndex > 0) currentIndex -= 1
                        },
                        enabled = currentIndex > 0
                    ) {
                        Icon(
                            Icons.Outlined.SkipPrevious,
                            contentDescription = "Previous scene",
                            tint = if (currentIndex > 0) Color.White else Color.Gray,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Spacer(Modifier.width(16.dp))
                    Surface(
                        shape = CircleShape,
                        color = CinemaPurple,
                        modifier = Modifier.size(58.dp),
                        onClick = {
                            if (!isPlaying && currentIndex == scenes.lastIndex && sceneProgress >= 1f) {
                                currentIndex = 0
                            }
                            isPlaying = !isPlaying
                        }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                                contentDescription = if (isPlaying) "Pause preview" else "Play preview",
                                tint = Color.White,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }
                    Spacer(Modifier.width(16.dp))
                    IconButton(
                        onClick = {
                            if (currentIndex < scenes.lastIndex) currentIndex += 1
                        },
                        enabled = currentIndex < scenes.lastIndex
                    ) {
                        Icon(
                            Icons.Outlined.SkipNext,
                            contentDescription = "Next scene",
                            tint = if (currentIndex < scenes.lastIndex) Color.White else Color.Gray,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
            }
        }
    }
}

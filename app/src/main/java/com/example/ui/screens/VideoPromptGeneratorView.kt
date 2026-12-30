package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ai.VideoPromptGenerationRequest
import com.example.data.model.CharacterProfile
import com.example.data.model.FilmProject
import com.example.data.model.SceneDurationOption
import com.example.data.model.StudioSettings
import com.example.data.model.VideoAspectRatio
import com.example.data.model.VideoPromptItem
import com.example.data.model.VideoPromptPlatform
import com.example.ui.AiTaskState
import com.example.ui.components.AiErrorBanner
import com.example.ui.components.CharacterSelectorChips
import com.example.ui.components.CopyExportActionBar
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.StudioDropdownField
import com.example.ui.components.copyToClipboard
import com.example.ui.components.studioTextFieldColors
import com.example.ui.theme.CinemaAmber
import com.example.ui.theme.MonoFontFamily

@Composable
fun VideoPromptGeneratorView(
    settings: StudioSettings,
    projects: List<FilmProject>,
    characters: List<CharacterProfile>,
    activeProject: FilmProject?,
    videoPromptState: AiTaskState<List<VideoPromptItem>>,
    onGenerate: (VideoPromptGenerationRequest) -> Unit,
    onUpdatePrompt: (VideoPromptItem) -> Unit,
    onSavePromptsToProject: (String, List<VideoPromptItem>) -> Unit,
    onExportTxt: (String, String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current

    var selectedProjectId by remember(activeProject?.id) { mutableStateOf(activeProject?.id) }
    var title by remember(activeProject?.id) { mutableStateOf(activeProject?.title ?: "") }
    var platform by remember(settings.defaultPromptStyle) { mutableStateOf(settings.defaultPromptStyle) }
    var aspectRatio by remember(settings.defaultVideoRatio) { mutableStateOf(settings.defaultVideoRatio) }
    var duration by remember(settings.defaultSceneDuration) { mutableStateOf(settings.defaultSceneDuration) }
    var shotCount by remember { mutableStateOf("4") }
    var summary by remember(activeProject?.id) {
        mutableStateOf(
            activeProject?.scenes?.take(4)?.joinToString("\n") {
                "Scene ${it.sceneNumber}: ${it.title} - ${it.environment} (${it.dialogue})"
            } ?: activeProject?.storyContent?.take(1500) ?: ""
        )
    }
    var selectedCastIds by remember(activeProject?.id) {
        mutableStateOf(activeProject?.attachedCharacterIds?.toSet() ?: emptySet())
    }

    val triggerGenerate = {
        val cast = characters.filter { it.id in selectedCastIds }
        onGenerate(
            VideoPromptGenerationRequest(
                title = title.trim().ifBlank { "AI Video Shot List" },
                storyOrSceneSummary = summary.trim().ifBlank {
                    "Atmospheric cinematic shot sequence with strong lighting, realism, and synchronized sound."
                },
                platform = platform,
                aspectRatio = aspectRatio,
                duration = duration,
                shotCount = shotCount.toIntOrNull()?.coerceIn(1, 10) ?: 4,
                cast = cast
            )
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Transparent disclaimer banner per requirements
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = CinemaAmber.copy(alpha = 0.12f),
            border = BorderStroke(1.dp, CinemaAmber.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = "Prompt studio notice",
                    tint = CinemaAmber,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = stringResource(R.string.video_prompt_notice),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Video Prompt Generator",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Tailored for Seedance 2.5, Veo, Flow & compatible AI video engines — 100% free locally.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(14.dp))

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (projects.isNotEmpty()) {
                    StudioDropdownField(
                        label = "Load From Project",
                        selectedText = projects.find { it.id == selectedProjectId }?.title ?: "Custom Input",
                        items = listOf<FilmProject?>(null) + projects,
                        itemLabel = { it?.title ?: "Custom Input" },
                        onItemSelected = { proj ->
                            selectedProjectId = proj?.id
                            if (proj != null) {
                                title = proj.title
                                selectedCastIds = proj.attachedCharacterIds.toSet()
                                summary = proj.scenes.take(4).joinToString("\n") {
                                    "Scene ${it.sceneNumber}: ${it.title} - ${it.environment}"
                                }.ifBlank { proj.storyContent.take(1500) }
                            }
                        }
                    )
                }

                StudioDropdownField(
                    label = "Target AI Video Platform",
                    selectedText = platform.displayName,
                    items = VideoPromptPlatform.entries,
                    itemLabel = { it.displayName },
                    onItemSelected = { platform = it }
                )

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StudioDropdownField(
                        label = "Aspect Ratio",
                        selectedText = aspectRatio.label,
                        items = VideoAspectRatio.entries,
                        itemLabel = { "${it.label} (${it.description})" },
                        onItemSelected = { aspectRatio = it },
                        modifier = Modifier.weight(1f)
                    )
                    StudioDropdownField(
                        label = "Duration",
                        selectedText = duration.label,
                        items = SceneDurationOption.entries,
                        itemLabel = { it.label },
                        onItemSelected = { duration = it },
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Sequence Title") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = studioTextFieldColors(),
                        modifier = Modifier.weight(1.4f)
                    )
                    OutlinedTextField(
                        value = shotCount,
                        onValueChange = { shotCount = it.filter(Char::isDigit) },
                        label = { Text("Shots") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = studioTextFieldColors(),
                        modifier = Modifier.weight(0.6f)
                    )
                }

                OutlinedTextField(
                    value = summary,
                    onValueChange = { summary = it },
                    label = { Text("Scene / Action Summary") },
                    placeholder = { Text("Describe the shots, setting, dialogue, and mood...") },
                    minLines = 4,
                    shape = RoundedCornerShape(14.dp),
                    colors = studioTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )

                CharacterSelectorChips(
                    characters = characters,
                    selectedIds = selectedCastIds,
                    onToggle = { id ->
                        selectedCastIds = if (id in selectedCastIds) selectedCastIds - id else selectedCastIds + id
                    }
                )

                GradientPrimaryButton(
                    text = if (videoPromptState is AiTaskState.Loading) "Building Prompts..." else "Generate Video Prompts",
                    onClick = triggerGenerate,
                    icon = Icons.Outlined.Videocam,
                    loading = videoPromptState is AiTaskState.Loading,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "generate_video_prompts_button"
                )
            }
        }

        when (videoPromptState) {
            is AiTaskState.Idle, is AiTaskState.Streaming -> Unit
            is AiTaskState.Loading -> {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Structuring camera, lip-sync, audio & consistency locks...", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(10.dp))
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
            }
            is AiTaskState.Error -> {
                AiErrorBanner(message = videoPromptState.message, onRetry = triggerGenerate)
            }
            is AiTaskState.Success -> {
                val prompts = videoPromptState.data
                val allText = remember(prompts) {
                    prompts.joinToString("\n\n=============================\n\n") { it.toCopyText() }
                }
                CopyExportActionBar(
                    onCopyAll = {
                        copyToClipboard(context, "All Video Prompts", allText)
                        onShowMessage("All ${prompts.size} video prompts copied")
                    },
                    onExportTxt = {
                        onExportTxt("${title.ifBlank { "video" }}_prompts", allText)
                    },
                    onSaveToProject = selectedProjectId?.let { pid ->
                        { onSavePromptsToProject(pid, prompts) }
                    },
                    saveLabel = "Save Prompts"
                )

                prompts.forEach { prompt ->
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = "${prompt.platform} • ${prompt.aspectRatio} • ${prompt.duration}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            IconButton(onClick = {
                                copyToClipboard(context, prompt.title, prompt.toCopyText())
                                onShowMessage("Shot ${prompt.sceneNumber} prompt copied")
                            }) {
                                Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy prompt", Modifier.size(20.dp))
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text("Shot ${prompt.sceneNumber}: ${prompt.title}", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = prompt.promptText,
                            onValueChange = { updated -> onUpdatePrompt(prompt.copy(promptText = updated)) },
                            label = { Text("Editable Video Prompt") },
                            minLines = 5,
                            textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily),
                            shape = RoundedCornerShape(12.dp),
                            colors = studioTextFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (prompt.cameraInstructions.isNotBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Camera: ${prompt.cameraInstructions}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                        if (prompt.audioAndLipSync.isNotBlank()) {
                            Text(
                                text = "Audio & Lip-Sync: ${prompt.audioAndLipSync}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (prompt.consistencyNotes.isNotBlank()) {
                            Text(
                                text = "Consistency: ${prompt.consistencyNotes}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

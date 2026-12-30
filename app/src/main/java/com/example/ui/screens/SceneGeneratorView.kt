package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.MovieCreation
import androidx.compose.material.icons.outlined.PlayArrow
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.core.StudioVoiceReader
import com.example.core.sharePlainText
import com.example.data.ai.SceneGenerationRequest
import com.example.data.model.CharacterProfile
import com.example.data.model.FilmProject
import com.example.data.model.SceneDurationOption
import com.example.data.model.SceneItem
import com.example.data.model.StoryCategory
import com.example.data.model.StoryLanguage
import com.example.data.model.StudioSettings
import com.example.data.model.VideoAspectRatio
import com.example.ui.AiTaskState
import com.example.ui.components.AiErrorBanner
import com.example.ui.components.AnimaticPreviewDialog
import com.example.ui.components.CharacterSelectorChips
import com.example.ui.components.CopyExportActionBar
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.StudioDropdownField
import com.example.ui.components.copyToClipboard
import com.example.ui.components.studioTextFieldColors
import com.example.ui.theme.DevanagariFontFamily
import com.example.ui.theme.MonoFontFamily
import java.io.File

@Composable
fun SceneGeneratorView(
    settings: StudioSettings,
    projects: List<FilmProject>,
    characters: List<CharacterProfile>,
    activeProject: FilmProject?,
    sceneState: AiTaskState<List<SceneItem>>,
    voiceReader: StudioVoiceReader,
    onGenerate: (SceneGenerationRequest) -> Unit,
    onUpdateScene: (SceneItem) -> Unit,
    onSaveScenesToProject: (String, List<SceneItem>) -> Unit,
    onExportTxt: (String, String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current

    var selectedProjectId by remember(activeProject?.id) { mutableStateOf(activeProject?.id) }
    var title by remember(activeProject?.id) { mutableStateOf(activeProject?.title ?: "") }
    var category by remember(activeProject?.id) { mutableStateOf(activeProject?.category ?: StoryCategory.SUPERNATURAL_HORROR) }
    var language by remember(activeProject?.id, settings.defaultLanguage) {
        mutableStateOf(activeProject?.language ?: settings.defaultLanguage)
    }
    var storyContext by remember(activeProject?.id) {
        mutableStateOf(activeProject?.storyContent?.take(1800) ?: "")
    }
    var sceneCount by remember { mutableStateOf("4") }
    var duration by remember(settings.defaultSceneDuration) { mutableStateOf(settings.defaultSceneDuration) }
    var aspectRatio by remember(settings.defaultVideoRatio) { mutableStateOf(settings.defaultVideoRatio) }
    var selectedCastIds by remember(activeProject?.id) {
        mutableStateOf(activeProject?.attachedCharacterIds?.toSet() ?: emptySet())
    }
    var showAnimatic by remember { mutableStateOf(false) }

    val triggerGenerate = {
        val cast = characters.filter { it.id in selectedCastIds }
        onGenerate(
            SceneGenerationRequest(
                title = title.trim().ifBlank { "Untitled Film" },
                category = category,
                storyContext = storyContext.trim().ifBlank {
                    "Create a compelling ${category.displayName} short film arc with high visual atmosphere."
                },
                sceneCount = sceneCount.toIntOrNull()?.coerceIn(1, 10) ?: 4,
                duration = duration,
                aspectRatio = aspectRatio,
                language = language,
                cast = cast
            )
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Cinematic Scene Generator",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "100% free local storyboard planner with locked cast appearance, image prompts, Seedance 2.5 video prompts & voice preview.",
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
                                category = proj.category
                                language = proj.language
                                storyContext = proj.storyContent.take(1800)
                                selectedCastIds = proj.attachedCharacterIds.toSet()
                            }
                        }
                    )
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Film Title") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = studioTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StudioDropdownField(
                        label = "Duration",
                        selectedText = duration.label,
                        items = SceneDurationOption.entries,
                        itemLabel = { it.label },
                        onItemSelected = { duration = it },
                        modifier = Modifier.weight(1f)
                    )
                    StudioDropdownField(
                        label = "Aspect Ratio",
                        selectedText = aspectRatio.label,
                        items = VideoAspectRatio.entries,
                        itemLabel = { "${it.label} (${it.description})" },
                        onItemSelected = { aspectRatio = it },
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = sceneCount,
                        onValueChange = { sceneCount = it.filter(Char::isDigit) },
                        label = { Text("Scene Count (1-10)") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = studioTextFieldColors(),
                        modifier = Modifier.weight(1f)
                    )
                    StudioDropdownField(
                        label = "Language",
                        selectedText = language.displayName,
                        items = StoryLanguage.entries,
                        itemLabel = { it.displayName },
                        onItemSelected = { language = it },
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = storyContext,
                    onValueChange = { storyContext = it },
                    label = { Text("Story / Concept Synopsis") },
                    placeholder = { Text("Paste story outline or key dramatic beats...") },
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
                    text = if (sceneState is AiTaskState.Loading) "Designing Scenes..." else "Generate Scene Breakdown",
                    onClick = triggerGenerate,
                    icon = Icons.Outlined.MovieCreation,
                    loading = sceneState is AiTaskState.Loading,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "generate_scenes_button"
                )
            }
        }

        when (sceneState) {
            is AiTaskState.Idle, is AiTaskState.Streaming -> Unit
            is AiTaskState.Loading -> {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Choreographing shots, lighting, and lip-sync prompts...", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(10.dp))
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
            }
            is AiTaskState.Error -> {
                AiErrorBanner(message = sceneState.message, onRetry = triggerGenerate)
            }
            is AiTaskState.Success -> {
                val scenes = sceneState.data
                val allText = remember(scenes) {
                    scenes.joinToString("\n\n=============================\n\n") { it.toCopyText() }
                }

                GradientPrimaryButton(
                    text = "Voice & Storyboard Preview (${scenes.size} Scenes)",
                    onClick = { showAnimatic = true },
                    icon = Icons.Outlined.PlayArrow,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "play_animatic_button"
                )

                CopyExportActionBar(
                    onCopyAll = {
                        copyToClipboard(context, "All Scenes", allText)
                        onShowMessage("All ${scenes.size} scenes copied")
                    },
                    onShare = {
                        sharePlainText(context, "${title.ifBlank { "Scenes" }} Breakdown", allText)
                    },
                    onExportTxt = {
                        onExportTxt("${title.ifBlank { "scenes" }}_breakdown", allText)
                    },
                    onSaveToProject = selectedProjectId?.let { pid ->
                        { onSaveScenesToProject(pid, scenes) }
                    },
                    saveLabel = "Save Scenes"
                )

                scenes.forEach { scene ->
                    SceneOutputCard(
                        scene = scene,
                        isDevanagari = language.isDevanagari,
                        onUpdateImagePrompt = { newPrompt ->
                            onUpdateScene(scene.copy(imagePrompt = newPrompt))
                        },
                        onUpdatePrompt = { newPrompt ->
                            onUpdateScene(scene.copy(videoPrompt = newPrompt))
                        },
                        onCopyImagePrompt = {
                            copyToClipboard(context, "Scene ${scene.sceneNumber} Image Prompt", scene.imagePrompt)
                            onShowMessage("Scene ${scene.sceneNumber} image prompt copied")
                        },
                        onCopyVideoPrompt = {
                            copyToClipboard(context, "Scene ${scene.sceneNumber} Video Prompt", scene.videoPrompt)
                            onShowMessage("Scene ${scene.sceneNumber} Seedance prompt copied")
                        },
                        onCopy = {
                            copyToClipboard(context, "Scene ${scene.sceneNumber}", scene.toCopyText())
                            onShowMessage("Scene ${scene.sceneNumber} full breakdown copied")
                        }
                    )
                }

                if (showAnimatic) {
                    AnimaticPreviewDialog(
                        projectTitle = title.ifBlank { "Scene Breakdown" },
                        languageDisplayName = language.displayName,
                        scenes = scenes,
                        voiceReader = voiceReader,
                        onDismiss = { showAnimatic = false }
                    )
                }
            }
        }
    }
}

@Composable
private fun SceneOutputCard(
    scene: SceneItem,
    isDevanagari: Boolean,
    onUpdateImagePrompt: (String) -> Unit,
    onUpdatePrompt: (String) -> Unit,
    onCopyImagePrompt: () -> Unit,
    onCopyVideoPrompt: () -> Unit,
    onCopy: () -> Unit
) {
    val frameFile = remember(scene.storyboardImagePath) {
        scene.storyboardImagePath.takeIf { it.isNotBlank() }?.let(::File)?.takeIf { it.exists() }
    }

    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                shape = RoundedCornerShape(99.dp),
                color = MaterialTheme.colorScheme.secondaryContainer
            ) {
                Text(
                    text = "SCENE ${scene.sceneNumber} • ${scene.duration}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
            IconButton(onClick = onCopy) {
                Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy scene ${scene.sceneNumber}", Modifier.size(20.dp))
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(scene.title, style = MaterialTheme.typography.titleMedium)

        if (frameFile != null) {
            Spacer(Modifier.height(10.dp))
            AsyncImage(
                model = frameFile,
                contentDescription = "Storyboard frame for Scene ${scene.sceneNumber}",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(14.dp))
            )
        }

        Spacer(Modifier.height(8.dp))
        SceneFieldRow("Environment", scene.environment)
        SceneFieldRow("Appearance", scene.characterAppearance)
        SceneFieldRow("Position", scene.characterPosition)
        SceneFieldRow("Actions", scene.characterActions)
        SceneFieldRow("Expressions", scene.facialExpressions)
        SceneFieldRow("Camera", "${scene.cameraAngle} • ${scene.cameraMovement}")
        SceneFieldRow("Lighting", "${scene.lighting} • ${scene.atmosphere}")
        if (scene.dialogue.isNotBlank()) {
            Spacer(Modifier.height(4.dp))
            Text("Dialogue:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary)
            Text(
                text = scene.dialogue,
                style = if (isDevanagari) {
                    MaterialTheme.typography.bodyMedium.copy(fontFamily = DevanagariFontFamily)
                } else {
                    MaterialTheme.typography.bodyMedium
                },
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        SceneFieldRow("Voice", scene.voiceInstructions)
        SceneFieldRow("SFX", scene.soundEffects)

        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Outlined.Image, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.secondary)
                Text(
                    text = "Cinematic Image Prompt",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            IconButton(onClick = onCopyImagePrompt) {
                Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy image prompt for scene ${scene.sceneNumber}", modifier = Modifier.size(18.dp))
            }
        }
        OutlinedTextField(
            value = scene.imagePrompt,
            onValueChange = onUpdateImagePrompt,
            label = { Text("Editable Image Prompt (Free Tools Ready)") },
            minLines = 3,
            textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily),
            shape = RoundedCornerShape(12.dp),
            colors = studioTextFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Outlined.MovieCreation, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                Text(
                    text = "Seedance 2.5 Video Prompt",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.primary
                )
            }
            IconButton(onClick = onCopyVideoPrompt) {
                Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy video prompt for scene ${scene.sceneNumber}", modifier = Modifier.size(18.dp))
            }
        }
        OutlinedTextField(
            value = scene.videoPrompt,
            onValueChange = onUpdatePrompt,
            label = { Text("Editable Seedance 2.5 Video Prompt") },
            minLines = 4,
            textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily),
            shape = RoundedCornerShape(12.dp),
            colors = studioTextFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun SceneFieldRow(label: String, value: String) {
    if (value.isBlank()) return
    Row(modifier = Modifier.padding(vertical = 2.dp)) {
        Text(
            text = "$label: ",
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

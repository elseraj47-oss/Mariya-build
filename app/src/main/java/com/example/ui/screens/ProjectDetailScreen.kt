package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.MovieCreation
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.core.StudioVoiceReader
import com.example.core.sharePlainText
import com.example.data.model.AudioPlan
import com.example.data.model.CharacterProfile
import com.example.data.model.FilmProject
import com.example.data.model.MusicMoodOption
import com.example.data.model.NarratorPreset
import com.example.data.model.VideoAspectRatio
import com.example.ui.components.StudioDropdownField
import com.example.ui.AiTaskState
import com.example.ui.components.AnimaticPreviewDialog
import com.example.ui.components.CategoryBadge
import com.example.ui.components.CopyExportActionBar
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.StudioEmptyState
import com.example.ui.components.copyToClipboard
import com.example.ui.components.studioTextFieldColors
import com.example.ui.theme.DevanagariFontFamily
import com.example.ui.theme.MonoFontFamily
import java.io.File

private enum class DetailTab(val label: String) {
    STORY("Story"),
    TIMELINE("Timeline"),
    SCENES("Scenes"),
    DIALOGUES("Dialogues"),
    PROMPTS("Video Prompts"),
    EXPORT("Export")
}

@Composable
fun ProjectDetailScreen(
    project: FilmProject,
    characters: List<CharacterProfile>,
    defaultVideoRatio: VideoAspectRatio,
    audioPlanState: AiTaskState<AudioPlan>,
    voiceReader: StudioVoiceReader,
    onBack: () -> Unit,
    onUpdateProject: (FilmProject) -> Unit,
    onUpdateProjectWithToast: (FilmProject, String?) -> Unit,
    onGenerateAudioPlan: (FilmProject, MusicMoodOption) -> Unit,
    onDuplicateProject: (FilmProject) -> Unit,
    onDeleteProject: (String) -> Unit,
    onLaunchToolForProject: (StudioToolTab, String) -> Unit,
    onExportTxt: (String, String) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val isSpeaking by voiceReader.isSpeaking.collectAsStateWithLifecycle()
    val activeUtteranceId by voiceReader.activeUtteranceId.collectAsStateWithLifecycle()

    var activeTab by remember { mutableStateOf(DetailTab.STORY) }
    var editableStory by remember(project.id, project.storyContent) { mutableStateOf(project.storyContent) }
    var showEditMeta by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showAnimatic by remember { mutableStateOf(false) }
    var narratorPreset by remember { mutableStateOf(NarratorPreset.DEEP_CINEMATIC) }

    val fullExportText = remember(project, characters) {
        project.toExportText(characters)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back")
                }
                Row {
                    IconButton(onClick = { showEditMeta = true }) {
                        Icon(Icons.Outlined.Edit, contentDescription = "Edit project details")
                    }
                    IconButton(onClick = { onDuplicateProject(project) }) {
                        Icon(Icons.Outlined.ContentCopy, contentDescription = "Duplicate project")
                    }
                    IconButton(onClick = { showDeleteConfirm = true }) {
                        Icon(
                            Icons.Outlined.DeleteOutline,
                            contentDescription = "Delete project",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }

        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                CategoryBadge(project.category)
                Spacer(Modifier.height(8.dp))
                Text(
                    text = project.title,
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${project.language.displayName} • ${project.durationMinutes} min • ${project.characterCount} cast • ${project.narrationStyle}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Atmosphere: ${project.atmosphere}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
                Spacer(Modifier.height(12.dp))
                CopyExportActionBar(
                    onCopyAll = {
                        copyToClipboard(context, project.title, fullExportText)
                        onShowMessage("Full dossier copied to clipboard")
                    },
                    onShare = {
                        sharePlainText(context, project.title, fullExportText)
                    },
                    onExportTxt = {
                        onExportTxt(project.title, fullExportText)
                    },
                    onSaveToProject = {
                        onUpdateProject(project.copy(storyContent = editableStory))
                    },
                    saveLabel = "Save Edits"
                )
            }
        }

        // Quick AI Jump Row
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = false,
                    onClick = { onLaunchToolForProject(StudioToolTab.STORY, project.id) },
                    leadingIcon = { Icon(Icons.Outlined.AutoAwesome, null, Modifier.size(16.dp)) },
                    label = { Text("Generate Story") }
                )
                FilterChip(
                    selected = false,
                    onClick = { onLaunchToolForProject(StudioToolTab.SCENES, project.id) },
                    leadingIcon = { Icon(Icons.Outlined.MovieCreation, null, Modifier.size(16.dp)) },
                    label = { Text("Build Scenes") }
                )
                FilterChip(
                    selected = false,
                    onClick = { onLaunchToolForProject(StudioToolTab.DIALOGUE, project.id) },
                    leadingIcon = { Icon(Icons.Outlined.RecordVoiceOver, null, Modifier.size(16.dp)) },
                    label = { Text("Write Dialogue") }
                )
                FilterChip(
                    selected = false,
                    onClick = { onLaunchToolForProject(StudioToolTab.VIDEO_PROMPTS, project.id) },
                    leadingIcon = { Icon(Icons.Outlined.Videocam, null, Modifier.size(16.dp)) },
                    label = { Text("Video Prompts") }
                )
            }
        }

        // Tab Switcher
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DetailTab.entries.forEach { tab ->
                    val countLabel = when (tab) {
                        DetailTab.STORY -> if (project.storyContent.isBlank()) "0" else "1"
                        DetailTab.TIMELINE -> project.scenes.size.toString()
                        DetailTab.SCENES -> project.scenes.size.toString()
                        DetailTab.DIALOGUES -> project.dialogues.size.toString()
                        DetailTab.PROMPTS -> project.videoPrompts.size.toString()
                        DetailTab.EXPORT -> "TXT/JSON"
                    }
                    FilterChip(
                        selected = activeTab == tab,
                        onClick = { activeTab = tab },
                        label = { Text("${tab.label} ($countLabel)") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    )
                }
            }
        }

        when (activeTab) {
            DetailTab.STORY -> {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = editableStory,
                            onValueChange = { editableStory = it },
                            label = { Text("Editable Story Script") },
                            minLines = 10,
                            shape = RoundedCornerShape(14.dp),
                            textStyle = if (project.language.isDevanagari) {
                                MaterialTheme.typography.bodyLarge.copy(fontFamily = DevanagariFontFamily)
                            } else {
                                MaterialTheme.typography.bodyLarge
                            },
                            colors = studioTextFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = { onUpdateProject(project.copy(storyContent = editableStory)) }
                            ) {
                                Icon(Icons.Outlined.Save, null, Modifier.size(16.dp))
                                Spacer(Modifier.size(6.dp))
                                Text("Save Story")
                            }
                            TextButton(
                                onClick = {
                                    if (isSpeaking) {
                                        voiceReader.stop()
                                    } else {
                                        voiceReader.speakSingle(
                                            lineId = "story_${project.id}",
                                            text = editableStory,
                                            languageDisplayName = project.language.displayName,
                                            isNarrator = true
                                        )
                                    }
                                }
                            ) {
                                Icon(
                                    if (isSpeaking && activeUtteranceId == "story_${project.id}") Icons.Outlined.Stop else Icons.Outlined.PlayArrow,
                                    null,
                                    Modifier.size(16.dp)
                                )
                                Spacer(Modifier.size(4.dp))
                                Text(if (isSpeaking && activeUtteranceId == "story_${project.id}") "Stop" else "Read Aloud")
                            }
                        }
                    }
                }
            }

            DetailTab.TIMELINE -> {
                item {
                    FilmTimelineEditorView(
                        project = project,
                        audioPlanState = audioPlanState,
                        onUpdateProject = onUpdateProjectWithToast,
                        onGenerateAudioPlan = { mood -> onGenerateAudioPlan(project, mood) },
                        onOpenAnimatic = { if (project.scenes.isNotEmpty()) showAnimatic = true else onShowMessage("Add a scene first to play animatic preview") }
                    )
                }
            }

            DetailTab.SCENES -> {
                if (project.scenes.isEmpty()) {
                    item {
                        StudioEmptyState(
                            icon = Icons.Outlined.MovieCreation,
                            title = "No scenes attached yet",
                            subtitle = "Generate scene-by-scene cinematic prompts with locked cast consistency and save them here.",
                            actionLabel = "Build Scenes",
                            onAction = { onLaunchToolForProject(StudioToolTab.SCENES, project.id) }
                        )
                    }
                } else {
                    item {
                        GradientPrimaryButton(
                            text = "Voice & Storyboard Preview (${project.scenes.size} Scenes)",
                            onClick = { showAnimatic = true },
                            icon = Icons.Outlined.PlayArrow,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    items(project.scenes, key = { it.id }) { scene ->
                        val frameFile = remember(scene.storyboardImagePath) {
                            scene.storyboardImagePath.takeIf { it.isNotBlank() }?.let(::File)?.takeIf { it.exists() }
                        }
                        var editableImagePrompt by remember(scene.id, scene.imagePrompt) { mutableStateOf(scene.imagePrompt) }
                        var editablePrompt by remember(scene.id, scene.videoPrompt) { mutableStateOf(scene.videoPrompt) }
                        val hasUnsaved = editableImagePrompt != scene.imagePrompt || editablePrompt != scene.videoPrompt

                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "SCENE ${scene.sceneNumber} • ${scene.duration}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                IconButton(
                                    onClick = {
                                        copyToClipboard(context, "Scene ${scene.sceneNumber}", scene.toCopyText())
                                        onShowMessage("Scene ${scene.sceneNumber} full prompt copied")
                                    }
                                ) {
                                    Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy scene ${scene.sceneNumber}", Modifier.size(18.dp))
                                }
                            }
                            Text(scene.title, style = MaterialTheme.typography.titleMedium)
                            if (frameFile != null) {
                                Spacer(Modifier.height(8.dp))
                                AsyncImage(
                                    model = frameFile,
                                    contentDescription = "Storyboard frame for scene ${scene.sceneNumber}",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(16f / 9f)
                                        .clip(RoundedCornerShape(12.dp))
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = editableImagePrompt,
                                onValueChange = { editableImagePrompt = it },
                                label = { Text("Cinematic Image Prompt") },
                                trailingIcon = {
                                    IconButton(
                                        onClick = {
                                            copyToClipboard(context, "Scene ${scene.sceneNumber} Image Prompt", editableImagePrompt)
                                            onShowMessage("Image prompt copied")
                                        }
                                    ) {
                                        Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy image prompt", Modifier.size(18.dp))
                                    }
                                },
                                minLines = 3,
                                textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily),
                                shape = RoundedCornerShape(12.dp),
                                colors = studioTextFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = editablePrompt,
                                onValueChange = { editablePrompt = it },
                                label = { Text("Seedance 2.5 Video Prompt") },
                                trailingIcon = {
                                    IconButton(
                                        onClick = {
                                            copyToClipboard(context, "Scene ${scene.sceneNumber} Video Prompt", editablePrompt)
                                            onShowMessage("Seedance prompt copied")
                                        }
                                    ) {
                                        Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy video prompt", Modifier.size(18.dp))
                                    }
                                },
                                minLines = 3,
                                textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily),
                                shape = RoundedCornerShape(12.dp),
                                colors = studioTextFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )
                            if (hasUnsaved) {
                                Spacer(Modifier.height(6.dp))
                                TextButton(
                                    onClick = {
                                        val updated = project.scenes.map {
                                            if (it.id == scene.id) {
                                                it.copy(imagePrompt = editableImagePrompt, videoPrompt = editablePrompt)
                                            } else it
                                        }
                                        onUpdateProjectWithToast(project.copy(scenes = updated), "Scene ${scene.sceneNumber} prompts saved")
                                    }
                                ) {
                                    Icon(Icons.Outlined.Save, null, Modifier.size(16.dp))
                                    Spacer(Modifier.size(4.dp))
                                    Text("Save Prompt Edits")
                                }
                            }
                        }
                    }
                }
            }

            DetailTab.DIALOGUES -> {
                if (project.dialogues.isEmpty()) {
                    item {
                        StudioEmptyState(
                            icon = Icons.Outlined.RecordVoiceOver,
                            title = "No dialogues attached yet",
                            subtitle = "Generate natural Hindi Devanagari dialogues with emotion and tone cues for this film.",
                            actionLabel = "Write Dialogue",
                            onAction = { onLaunchToolForProject(StudioToolTab.DIALOGUE, project.id) }
                        )
                    }
                } else {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            StudioDropdownField(
                                label = "Narrator Voice Preset",
                                selectedText = narratorPreset.label,
                                items = NarratorPreset.entries.filter { it != NarratorPreset.NONE },
                                itemLabel = { it.label },
                                onItemSelected = { narratorPreset = it }
                            )
                            GradientPrimaryButton(
                                text = if (isSpeaking) "Stop Table-Read" else "Table-Read All Dialogues",
                                onClick = {
                                    if (isSpeaking) {
                                        voiceReader.stop()
                                    } else {
                                        val pitches = listOf(1.0f, 1.12f, 0.94f, 1.20f)
                                        val speakerMap = project.dialogues.filterNot { it.isNarrator }
                                            .map { it.speaker }
                                            .distinct()
                                            .mapIndexed { idx, name -> name to pitches[idx % pitches.size] }
                                            .toMap()
                                        voiceReader.speakCustomSequence(
                                            lines = project.dialogues.map { d ->
                                                if (d.isNarrator) {
                                                    StudioVoiceReader.VoiceReadLine(
                                                        id = d.id,
                                                        text = d.textDevanagari,
                                                        isNarrator = true,
                                                        pitch = narratorPreset.voicePitch,
                                                        rate = narratorPreset.voiceRate
                                                    )
                                                } else {
                                                    StudioVoiceReader.VoiceReadLine(
                                                        id = d.id,
                                                        text = d.textDevanagari,
                                                        isNarrator = false,
                                                        pitch = speakerMap[d.speaker] ?: 1.0f,
                                                        rate = 0.96f
                                                    )
                                                }
                                            },
                                            languageDisplayName = project.language.displayName
                                        )
                                    }
                                },
                                icon = if (isSpeaking) Icons.Outlined.Stop else Icons.Outlined.PlayArrow,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                    items(project.dialogues, key = { it.id }) { line ->
                        val isPlayingThis = isSpeaking && activeUtteranceId == line.id
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            borderColor = if (isPlayingThis) MaterialTheme.colorScheme.secondary else null
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "SC ${line.sceneNumber} • ${if (line.isNarrator) "NARRATOR" else line.speaker.uppercase()}",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                                Row {
                                    IconButton(
                                        onClick = {
                                            if (isPlayingThis) voiceReader.stop()
                                            else voiceReader.speakSingle(
                                                lineId = line.id,
                                                text = line.textDevanagari,
                                                languageDisplayName = project.language.displayName,
                                                isNarrator = line.isNarrator,
                                                pitchOverride = if (line.isNarrator) narratorPreset.voicePitch else null,
                                                rateOverride = if (line.isNarrator) narratorPreset.voiceRate else null
                                            )
                                        }
                                    ) {
                                        Icon(
                                            if (isPlayingThis) Icons.Outlined.Stop else Icons.Outlined.PlayArrow,
                                            contentDescription = if (isPlayingThis) "Stop" else "Play line",
                                            Modifier.size(20.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            copyToClipboard(context, line.speaker, line.toCopyText())
                                            onShowMessage("Dialogue copied")
                                        }
                                    ) {
                                        Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy dialogue", Modifier.size(18.dp))
                                    }
                                }
                            }
                            Text(
                                text = line.textDevanagari,
                                style = MaterialTheme.typography.bodyLarge.copy(fontFamily = DevanagariFontFamily),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "${line.emotion} • ${line.voiceTone}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            DetailTab.PROMPTS -> {
                if (project.videoPrompts.isEmpty()) {
                    item {
                        StudioEmptyState(
                            icon = Icons.Outlined.Videocam,
                            title = "No video prompts attached yet",
                            subtitle = "Generate Veo, Flow, or universal AI video prompts for every shot of this project.",
                            actionLabel = "Create Video Prompts",
                            onAction = { onLaunchToolForProject(StudioToolTab.VIDEO_PROMPTS, project.id) }
                        )
                    }
                } else {
                    items(project.videoPrompts, key = { it.id }) { prompt ->
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${prompt.platform} • ${prompt.aspectRatio} • ${prompt.duration}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                IconButton(
                                    onClick = {
                                        copyToClipboard(context, prompt.title, prompt.toCopyText())
                                        onShowMessage("Prompt copied")
                                    }
                                ) {
                                    Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy prompt", Modifier.size(18.dp))
                                }
                            }
                            Text("Shot ${prompt.sceneNumber}: ${prompt.title}", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(6.dp))
                            Text(
                                prompt.promptText,
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            DetailTab.EXPORT -> {
                item {
                    ExportStudioView(
                        project = project,
                        characters = characters,
                        defaultVideoRatio = defaultVideoRatio,
                        onExportTxt = onExportTxt,
                        onOpenAnimatic = {
                            if (project.scenes.isNotEmpty()) showAnimatic = true
                            else onShowMessage("Add at least one scene to preview the voice & storyboard")
                        }
                    )
                }
            }
        }

        item { Spacer(Modifier.height(24.dp)) }
    }

    if (showAnimatic && project.scenes.isNotEmpty()) {
        AnimaticPreviewDialog(
            projectTitle = project.title,
            languageDisplayName = project.language.displayName,
            scenes = project.scenes,
            voiceReader = voiceReader,
            onDismiss = { showAnimatic = false }
        )
    }

    if (showEditMeta) {
        ProjectFormDialog(
            titleHeading = "Edit Project Details",
            initialProject = project,
            onDismiss = { showEditMeta = false },
            onSave = { title, category, lang, duration, charCount, atmosphere, hook, ending, narration ->
                onUpdateProject(
                    project.copy(
                        title = title,
                        category = category,
                        language = lang,
                        durationMinutes = duration,
                        characterCount = charCount,
                        atmosphere = atmosphere,
                        openingHook = hook,
                        endingStyle = ending,
                        narrationStyle = narration
                    )
                )
                showEditMeta = false
            }
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete Project?") },
            text = { Text("Delete \"${project.title}\" permanently from local storage?") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteProject(project.id)
                        showDeleteConfirm = false
                        onBack()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
            }
        )
    }
}

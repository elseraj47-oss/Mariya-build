package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AudioPlan
import com.example.data.model.DurationAllocator
import com.example.data.model.FilmProject
import com.example.data.model.MusicMoodOption
import com.example.data.model.SceneItem
import com.example.ui.AiTaskState
import com.example.ui.components.AiErrorBanner
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.StudioDropdownField
import com.example.ui.components.studioTextFieldColors
import com.example.ui.theme.CinemaAmber
import com.example.ui.theme.CinemaOrange
import com.example.ui.theme.CinemaPurple
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.StatusSuccess
import java.util.UUID

@Composable
fun FilmTimelineEditorView(
    project: FilmProject,
    audioPlanState: AiTaskState<AudioPlan>,
    onUpdateProject: (FilmProject, String?) -> Unit,
    onGenerateAudioPlan: (MusicMoodOption) -> Unit,
    onOpenAnimatic: () -> Unit
) {
    var editingScene by remember { mutableStateOf<SceneItem?>(null) }
    var showAddScene by remember { mutableStateOf(false) }
    var selectedMood by remember { mutableStateOf(MusicMoodOption.HORROR_AMBIENCE) }

    val totalSeconds = remember(project.scenes) {
        project.scenes.sumOf { DurationAllocator.parseSceneSeconds(it.duration) }
    }

    val audio = project.audioPlan

    fun commitScenes(updated: List<SceneItem>, message: String) {
        val renumbered = updated.mapIndexed { idx, s -> s.copy(sceneNumber = idx + 1) }
        onUpdateProject(project.copy(scenes = renumbered), message)
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Multi-Track Visual Timeline
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            borderColor = ElectricBlue.copy(alpha = 0.30f)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Film Timeline Editor",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${project.scenes.size} scenes • Total ${DurationAllocator.formatClock(totalSeconds)} (${totalSeconds}s)",
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
                        color = ElectricBlue
                    )
                }
                OutlinedButton(
                    onClick = { showAddScene = true },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Outlined.Add, null, Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Add")
                }
            }

            Spacer(Modifier.height(12.dp))

            if (project.scenes.isEmpty()) {
                Text(
                    text = "Add scenes manually or generate them with AI to populate the multi-track timeline.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                // Horizontal Multi-Track Lane
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Track 1: Video / Scenes
                    TimelineTrackLabelRow(
                        label = "VIDEO",
                        color = CinemaPurple,
                        icon = Icons.Outlined.Videocam
                    ) {
                        project.scenes.forEach { scene ->
                            val sec = DurationAllocator.parseSceneSeconds(scene.duration)
                            val widthDp = (sec * 16).coerceIn(88, 220).dp
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = CinemaPurple.copy(alpha = 0.25f),
                                border = BorderStroke(1.dp, CinemaPurple.copy(alpha = 0.65f)),
                                onClick = { editingScene = scene },
                                modifier = Modifier.width(widthDp).height(48.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "S${scene.sceneNumber}: ${scene.title}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = scene.duration,
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                                        color = ElectricBlue
                                    )
                                }
                            }
                        }
                    }

                    // Track 2: Voice / Dialogue
                    TimelineTrackLabelRow(
                        label = "VOICE",
                        color = ElectricBlue,
                        icon = Icons.Outlined.RecordVoiceOver
                    ) {
                        project.scenes.forEach { scene ->
                            val sec = DurationAllocator.parseSceneSeconds(scene.duration)
                            val widthDp = (sec * 16).coerceIn(88, 220).dp
                            val lineCount = project.dialogues.count { it.sceneNumber == scene.sceneNumber }
                            val hasText = scene.dialogue.isNotBlank() || lineCount > 0
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (hasText) ElectricBlue.copy(alpha = 0.20f) else Color.White.copy(alpha = 0.05f),
                                border = BorderStroke(1.dp, if (hasText) ElectricBlue.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.12f)),
                                modifier = Modifier.width(widthDp).height(34.dp)
                            ) {
                                Box(modifier = Modifier.padding(horizontal = 8.dp), contentAlignment = Alignment.CenterStart) {
                                    Text(
                                        text = when {
                                            lineCount > 0 -> "$lineCount VO line(s)"
                                            scene.dialogue.isNotBlank() -> scene.dialogue
                                            else -> "Silent beat"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (hasText) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    // Track 3: Music Score
                    val totalWidthDp = project.scenes.sumOf {
                        (DurationAllocator.parseSceneSeconds(it.duration) * 16).coerceIn(88, 220)
                    }.dp
                    TimelineTrackLabelRow(
                        label = "MUSIC",
                        color = CinemaOrange,
                        icon = Icons.Outlined.MusicNote
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = CinemaOrange.copy(alpha = 0.20f),
                            border = BorderStroke(1.dp, CinemaOrange.copy(alpha = 0.55f)),
                            modifier = Modifier.width(totalWidthDp.coerceAtLeast(180.dp)).height(32.dp)
                        ) {
                            Box(modifier = Modifier.padding(horizontal = 10.dp), contentAlignment = Alignment.CenterStart) {
                                Text(
                                    text = audio.musicTheme.ifBlank { "No score plan yet — generate below" },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    // Track 4: SFX
                    TimelineTrackLabelRow(
                        label = "SFX",
                        color = StatusSuccess,
                        icon = Icons.Outlined.GraphicEq
                    ) {
                        project.scenes.forEach { scene ->
                            val sec = DurationAllocator.parseSceneSeconds(scene.duration)
                            val widthDp = (sec * 16).coerceIn(88, 220).dp
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (scene.soundEffects.isNotBlank()) StatusSuccess.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.04f),
                                border = BorderStroke(1.dp, if (scene.soundEffects.isNotBlank()) StatusSuccess.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.10f)),
                                modifier = Modifier.width(widthDp).height(30.dp)
                            ) {
                                Box(modifier = Modifier.padding(horizontal = 8.dp), contentAlignment = Alignment.CenterStart) {
                                    Text(
                                        text = scene.soundEffects.ifBlank { "Ambient" },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (scene.soundEffects.isNotBlank()) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                GradientPrimaryButton(
                    text = "Preview Timeline Animatic (${DurationAllocator.formatClock(totalSeconds)})",
                    onClick = onOpenAnimatic,
                    icon = Icons.Outlined.PlayArrow,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Audio & Music Mixer Card
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Text("Audio & Sound Design Engine", style = MaterialTheme.typography.titleMedium)
            Text(
                text = "Royalty-free cue planning + track mix balance (no copyrighted tracks).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(10.dp))

            StudioDropdownField(
                label = "Genre Music Mood",
                selectedText = selectedMood.label,
                items = MusicMoodOption.entries,
                itemLabel = { it.label },
                onItemSelected = { selectedMood = it }
            )
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = { onGenerateAudioPlan(selectedMood) },
                enabled = audioPlanState !is AiTaskState.Loading,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (audioPlanState is AiTaskState.Loading) {
                    CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                    Text("Composing Cue Plan...")
                } else {
                    Icon(Icons.Outlined.AutoAwesome, null, Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Generate Music & SFX Cue Sheet")
                }
            }
            if (audioPlanState is AiTaskState.Error) {
                Spacer(Modifier.height(8.dp))
                AiErrorBanner(message = audioPlanState.message)
            }
            if (audio.musicTheme.isNotBlank() || audio.sfxOverview.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                if (audio.musicTheme.isNotBlank()) {
                    Text("Music Theme: ${audio.musicTheme}", style = MaterialTheme.typography.bodySmall, color = CinemaAmber)
                }
                if (audio.musicCueNotes.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(audio.musicCueNotes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                }
                if (audio.sfxOverview.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text("SFX Design: ${audio.sfxOverview}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                }
            }

            Spacer(Modifier.height(12.dp))
            VolumeSliderRow(
                label = "Voiceover",
                value = audio.voiceVolume,
                onChange = { onUpdateProject(project.copy(audioPlan = audio.copy(voiceVolume = it)), null) }
            )
            VolumeSliderRow(
                label = "Background Music",
                value = audio.musicVolume,
                onChange = { onUpdateProject(project.copy(audioPlan = audio.copy(musicVolume = it)), null) }
            )
            VolumeSliderRow(
                label = "Sound Effects",
                value = audio.sfxVolume,
                onChange = { onUpdateProject(project.copy(audioPlan = audio.copy(sfxVolume = it)), null) }
            )
        }

        // Scene Reorder / Edit / Duplicate / Delete List
        if (project.scenes.isNotEmpty()) {
            Text("Arrange Scenes", style = MaterialTheme.typography.titleMedium)
            project.scenes.forEachIndexed { idx, scene ->
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "SCENE ${scene.sceneNumber} • ${scene.duration}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Text(
                                text = scene.title,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Row {
                            IconButton(
                                onClick = {
                                    if (idx > 0) {
                                        val list = project.scenes.toMutableList()
                                        val item = list.removeAt(idx)
                                        list.add(idx - 1, item)
                                        commitScenes(list, "Moved scene up")
                                    }
                                },
                                enabled = idx > 0
                            ) { Icon(Icons.Outlined.ArrowUpward, contentDescription = "Move up", Modifier.size(18.dp)) }
                            IconButton(
                                onClick = {
                                    if (idx < project.scenes.lastIndex) {
                                        val list = project.scenes.toMutableList()
                                        val item = list.removeAt(idx)
                                        list.add(idx + 1, item)
                                        commitScenes(list, "Moved scene down")
                                    }
                                },
                                enabled = idx < project.scenes.lastIndex
                            ) { Icon(Icons.Outlined.ArrowDownward, contentDescription = "Move down", Modifier.size(18.dp)) }
                            IconButton(onClick = { editingScene = scene }) {
                                Icon(Icons.Outlined.Edit, contentDescription = "Edit scene", Modifier.size(18.dp))
                            }
                            IconButton(onClick = {
                                val list = project.scenes.toMutableList()
                                list.add(idx + 1, scene.copy(id = UUID.randomUUID().toString(), title = "${scene.title} (Copy)"))
                                commitScenes(list, "Scene duplicated")
                            }) { Icon(Icons.Outlined.ContentCopy, contentDescription = "Duplicate scene", Modifier.size(18.dp)) }
                            IconButton(onClick = {
                                commitScenes(project.scenes.filterNot { it.id == scene.id }, "Scene deleted")
                            }) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete scene", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddScene) {
        SceneEditDialog(
            heading = "Add New Scene",
            initial = SceneItem(
                id = UUID.randomUUID().toString(),
                sceneNumber = project.scenes.size + 1,
                title = "Scene ${project.scenes.size + 1}",
                duration = "10s",
                environment = "",
                characterAppearance = "",
                characterPosition = "",
                characterActions = "",
                facialExpressions = "",
                cameraAngle = "Medium Shot",
                cameraMovement = "Slow push-in",
                lighting = "Moody cinematic contrast",
                atmosphere = project.atmosphere,
                dialogue = "",
                voiceInstructions = "",
                soundEffects = "",
                videoPrompt = ""
            ),
            onDismiss = { showAddScene = false },
            onSave = { newScene ->
                commitScenes(project.scenes + newScene, "Scene added")
                showAddScene = false
            }
        )
    }

    editingScene?.let { current ->
        SceneEditDialog(
            heading = "Edit Scene ${current.sceneNumber}",
            initial = current,
            onDismiss = { editingScene = null },
            onSave = { updated ->
                commitScenes(project.scenes.map { if (it.id == current.id) updated else it }, "Scene updated")
                editingScene = null
            }
        )
    }
}

@Composable
private fun TimelineTrackLabelRow(
    label: String,
    color: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    content: @Composable () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.width(64.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, null, tint = color, modifier = Modifier.size(14.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = color
            )
        }
        content()
    }
}

@Composable
private fun VolumeSliderRow(
    label: String,
    value: Float,
    onChange: (Float) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.bodySmall)
            Text("${(value * 100).toInt()}%", style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily))
        }
        Slider(value = value, onValueChange = onChange)
    }
}

@Composable
private fun SceneEditDialog(
    heading: String,
    initial: SceneItem,
    onDismiss: () -> Unit,
    onSave: (SceneItem) -> Unit
) {
    var title by remember { mutableStateOf(initial.title) }
    var duration by remember { mutableStateOf(initial.duration) }
    var environment by remember { mutableStateOf(initial.environment) }
    var actions by remember { mutableStateOf(initial.characterActions) }
    var cameraAngle by remember { mutableStateOf(initial.cameraAngle) }
    var cameraMovement by remember { mutableStateOf(initial.cameraMovement) }
    var dialogue by remember { mutableStateOf(initial.dialogue) }
    var sfx by remember { mutableStateOf(initial.soundEffects) }
    var prompt by remember { mutableStateOf(initial.videoPrompt) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(heading) },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Scene Title") }, colors = studioTextFieldColors(), modifier = Modifier.fillMaxWidth())
                }
                item {
                    OutlinedTextField(value = duration, onValueChange = { duration = it }, label = { Text("Duration (e.g. 10s)") }, colors = studioTextFieldColors(), modifier = Modifier.fillMaxWidth())
                }
                item {
                    OutlinedTextField(value = environment, onValueChange = { environment = it }, label = { Text("Location / Environment") }, colors = studioTextFieldColors(), modifier = Modifier.fillMaxWidth())
                }
                item {
                    OutlinedTextField(value = actions, onValueChange = { actions = it }, label = { Text("Character Actions") }, colors = studioTextFieldColors(), modifier = Modifier.fillMaxWidth())
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = cameraAngle, onValueChange = { cameraAngle = it }, label = { Text("Angle") }, colors = studioTextFieldColors(), modifier = Modifier.weight(1f))
                        OutlinedTextField(value = cameraMovement, onValueChange = { cameraMovement = it }, label = { Text("Movement") }, colors = studioTextFieldColors(), modifier = Modifier.weight(1f))
                    }
                }
                item {
                    OutlinedTextField(value = dialogue, onValueChange = { dialogue = it }, label = { Text("Dialogue / Narration") }, colors = studioTextFieldColors(), modifier = Modifier.fillMaxWidth())
                }
                item {
                    OutlinedTextField(value = sfx, onValueChange = { sfx = it }, label = { Text("Sound Effects") }, colors = studioTextFieldColors(), modifier = Modifier.fillMaxWidth())
                }
                item {
                    OutlinedTextField(value = prompt, onValueChange = { prompt = it }, label = { Text("Video Prompt") }, minLines = 3, colors = studioTextFieldColors(), modifier = Modifier.fillMaxWidth())
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                onSave(
                    initial.copy(
                        title = title.trim().ifBlank { initial.title },
                        duration = duration.trim().ifBlank { "10s" },
                        environment = environment.trim(),
                        characterActions = actions.trim(),
                        cameraAngle = cameraAngle.trim(),
                        cameraMovement = cameraMovement.trim(),
                        dialogue = dialogue.trim(),
                        soundEffects = sfx.trim(),
                        videoPrompt = prompt.trim()
                    )
                )
            }) { Text("Save Scene") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

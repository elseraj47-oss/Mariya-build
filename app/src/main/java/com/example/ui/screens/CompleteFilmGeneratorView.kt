package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.MovieCreation
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.CompleteFilmRequest
import com.example.data.model.DialogueStyleOption
import com.example.data.model.FilmDurationTarget
import com.example.data.model.MusicMoodOption
import com.example.data.model.NarratorPreset
import com.example.data.model.PipelineStageItem
import com.example.data.model.PipelineStageStatus
import com.example.data.model.StoryCategory
import com.example.data.model.StoryLanguage
import com.example.data.model.StudioSettings
import com.example.data.model.VideoAspectRatio
import com.example.data.model.VideoResolutionTarget
import com.example.data.model.VisualStyleOption
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.StudioDropdownField
import com.example.ui.components.studioTextFieldColors
import com.example.ui.theme.CinemaAmber
import com.example.ui.theme.CinemaPurple
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusSuccess

@Composable
fun CompleteFilmGeneratorView(
    settings: StudioSettings,
    isRunning: Boolean,
    stages: List<PipelineStageItem>,
    createdProjectId: String?,
    onStartPipeline: (CompleteFilmRequest) -> Unit,
    onOpenCreatedProject: (String) -> Unit
) {
    var storyIdea by remember { mutableStateOf("") }
    var titleHint by remember { mutableStateOf("") }
    var genre by remember { mutableStateOf(StoryCategory.SUPERNATURAL_HORROR) }
    var duration by remember { mutableStateOf(FilmDurationTarget.SEC_60) }
    var language by remember(settings.defaultLanguage) { mutableStateOf(settings.defaultLanguage) }
    var visualStyle by remember { mutableStateOf(VisualStyleOption.PHOTOREALISTIC) }
    var aspectRatio by remember(settings.defaultVideoRatio) { mutableStateOf(settings.defaultVideoRatio) }
    var resolution by remember { mutableStateOf(VideoResolutionTarget.RES_1080P) }
    var characterCount by remember { mutableStateOf("3") }
    var narratorPreset by remember { mutableStateOf(NarratorPreset.DEEP_CINEMATIC) }
    var musicMood by remember { mutableStateOf(MusicMoodOption.HORROR_AMBIENCE) }
    var dialogueStyle by remember { mutableStateOf(DialogueStyleOption.DRAMATIC_CINEMATIC) }

    val completedCount = remember(stages) {
        stages.count { it.status == PipelineStageStatus.DONE }
    }
    val progressFraction = if (stages.isNotEmpty()) completedCount.toFloat() / stages.size else 0f

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            borderColor = CinemaPurple.copy(alpha = 0.35f)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Outlined.MovieCreation, null, tint = ElectricBlue, modifier = Modifier.size(22.dp))
                Column {
                    Text(
                        text = "Complete 1-Minute Film Planner",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "100% Free • One idea → story, cast lock, 6 scenes (60s exact), image prompts, Seedance 2.5 prompts, Hindi dialogue & BGM/SFX",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = storyIdea,
                    onValueChange = { storyIdea = it },
                    label = { Text("Your Story Idea *") },
                    placeholder = { Text("e.g., A lonely night watchman hears his own voice calling from an ancient sealed temple door...") },
                    minLines = 3,
                    shape = RoundedCornerShape(14.dp),
                    colors = studioTextFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("complete_film_idea_input")
                )

                OutlinedTextField(
                    value = titleHint,
                    onValueChange = { titleHint = it },
                    label = { Text("Film Title (optional)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = studioTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )

                StudioDropdownField(
                    label = "Film Genre (15 Genres)",
                    selectedText = genre.displayName,
                    items = StoryCategory.entries,
                    itemLabel = { it.displayName },
                    onItemSelected = { genre = it }
                )

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StudioDropdownField(
                        label = "Duration",
                        selectedText = duration.label,
                        items = FilmDurationTarget.entries,
                        itemLabel = { "${it.label} (${it.recommendedScenes} scenes)" },
                        onItemSelected = { duration = it },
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
                        label = "Resolution",
                        selectedText = resolution.label,
                        items = VideoResolutionTarget.entries,
                        itemLabel = { it.label },
                        onItemSelected = { resolution = it },
                        modifier = Modifier.weight(1f)
                    )
                }

                StudioDropdownField(
                    label = "Visual Style",
                    selectedText = visualStyle.label,
                    items = VisualStyleOption.entries,
                    itemLabel = { it.label },
                    onItemSelected = { visualStyle = it }
                )

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = characterCount,
                        onValueChange = { characterCount = it.filter(Char::isDigit) },
                        label = { Text("Cast # (1–6)") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = studioTextFieldColors(),
                        modifier = Modifier.weight(0.55f)
                    )
                    StudioDropdownField(
                        label = "Dialogue Style",
                        selectedText = dialogueStyle.label,
                        items = DialogueStyleOption.entries,
                        itemLabel = { it.label },
                        onItemSelected = { dialogueStyle = it },
                        modifier = Modifier.weight(1.45f)
                    )
                }

                StudioDropdownField(
                    label = "Narrator Preference",
                    selectedText = narratorPreset.label,
                    items = NarratorPreset.entries,
                    itemLabel = { it.label },
                    onItemSelected = { narratorPreset = it }
                )

                StudioDropdownField(
                    label = "Music & Sound Mood",
                    selectedText = musicMood.label,
                    items = MusicMoodOption.entries,
                    itemLabel = { it.label },
                    onItemSelected = { musicMood = it }
                )

                // 100% Free On-Device Transparency Badge
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = StatusSuccess.copy(alpha = 0.10f),
                    border = BorderStroke(1.dp, StatusSuccess.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Outlined.CheckCircle, null, tint = StatusSuccess, modifier = Modifier.size(18.dp))
                        Text(
                            text = "100% Free Local Pre-Production: Zero API keys, zero billing, zero credits. Generates editable scripts, image prompts & Seedance 2.5 prompts ready to copy or export.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Spacer(Modifier.height(2.dp))
                GradientPrimaryButton(
                    text = if (isRunning) "Running Production Pipeline..." else "Launch Complete AI Film (${duration.label})",
                    onClick = {
                        onStartPipeline(
                            CompleteFilmRequest(
                                storyIdea = storyIdea.trim(),
                                titleHint = titleHint.trim(),
                                genre = genre,
                                duration = duration,
                                language = language,
                                visualStyle = visualStyle,
                                aspectRatio = aspectRatio,
                                resolution = resolution,
                                characterCount = characterCount.toIntOrNull()?.coerceIn(1, 6) ?: 3,
                                narratorPreset = narratorPreset,
                                musicPreference = musicMood,
                                dialogueStyle = dialogueStyle
                            )
                        )
                    },
                    icon = Icons.Outlined.AutoAwesome,
                    loading = isRunning,
                    enabled = storyIdea.isNotBlank() && !isRunning,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "launch_complete_film_button"
                )
            }
        }

        // 14-Stage Live Production Progress Dashboard
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Production Pipeline (14 Stages)",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "$completedCount / ${stages.size}",
                    style = MaterialTheme.typography.labelMedium,
                    color = ElectricBlue
                )
            }
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { progressFraction },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(99.dp)),
                color = if (isRunning) ElectricBlue else StatusSuccess,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
            )

            if (createdProjectId != null) {
                Spacer(Modifier.height(12.dp))
                GradientPrimaryButton(
                    text = "Open Project & Timeline Editor",
                    onClick = { onOpenCreatedProject(createdProjectId) },
                    icon = Icons.Outlined.OpenInNew,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "open_pipeline_project_button"
                )
            }

            Spacer(Modifier.height(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                stages.forEach { stage ->
                    PipelineStageRow(stage = stage)
                }
            }
        }
    }
}

@Composable
private fun PipelineStageRow(stage: PipelineStageItem) {
    val accentColor = when (stage.status) {
        PipelineStageStatus.DONE -> StatusSuccess
        PipelineStageStatus.RUNNING -> ElectricBlue
        PipelineStageStatus.EXTERNAL_REQUIRED -> CinemaAmber
        PipelineStageStatus.ERROR -> StatusError
        PipelineStageStatus.PENDING -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (stage.status == PipelineStageStatus.RUNNING) {
            ElectricBlue.copy(alpha = 0.10f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.7f)
        },
        border = BorderStroke(
            width = 1.dp,
            color = if (stage.status == PipelineStageStatus.PENDING) {
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
            } else {
                accentColor.copy(alpha = 0.4f)
            }
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                when (stage.status) {
                    PipelineStageStatus.RUNNING -> CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = ElectricBlue
                    )
                    PipelineStageStatus.DONE -> Icon(Icons.Outlined.CheckCircle, null, tint = StatusSuccess, modifier = Modifier.size(16.dp))
                    PipelineStageStatus.EXTERNAL_REQUIRED -> Icon(Icons.Outlined.CloudOff, null, tint = CinemaAmber, modifier = Modifier.size(16.dp))
                    PipelineStageStatus.ERROR -> Icon(Icons.Outlined.ErrorOutline, null, tint = StatusError, modifier = Modifier.size(16.dp))
                    PipelineStageStatus.PENDING -> Icon(Icons.Outlined.Schedule, null, tint = accentColor, modifier = Modifier.size(15.dp))
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${stage.index}. ${stage.title}",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stage.detail,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = stage.status.badge.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = accentColor
            )
        }
    }
}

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
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DataObject
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.core.sharePlainText
import com.example.data.model.CharacterProfile
import com.example.data.model.DurationAllocator
import com.example.data.model.FilmProject
import com.example.data.model.VideoAspectRatio
import com.example.data.model.VideoResolutionTarget
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.StudioDropdownField
import com.example.ui.theme.CinemaAmber
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.StatusSuccess

@Composable
fun ExportStudioView(
    project: FilmProject,
    characters: List<CharacterProfile>,
    defaultVideoRatio: VideoAspectRatio,
    onExportTxt: (String, String) -> Unit,
    onOpenAnimatic: () -> Unit
) {
    val context = LocalContext.current
    var targetRatio by remember(defaultVideoRatio) { mutableStateOf(defaultVideoRatio) }
    var targetResolution by remember { mutableStateOf(VideoResolutionTarget.RES_1080P) }

    val totalSceneSeconds = remember(project.scenes) {
        project.scenes.sumOf { DurationAllocator.parseSceneSeconds(it.duration) }
    }
    val imagePromptCount = remember(project.scenes) {
        project.scenes.count { it.imagePrompt.isNotBlank() }
    }
    val hasAudioPlan = remember(project.audioPlan) {
        project.audioPlan.musicTheme.isNotBlank() || project.audioPlan.sfxOverview.isNotBlank()
    }

    val exportText = remember(project, characters) {
        project.toExportText(characters)
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Format & Duration Validation
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            borderColor = ElectricBlue.copy(alpha = 0.30f)
        ) {
            Text("Export Studio (100% Free)", style = MaterialTheme.typography.titleLarge)
            Text(
                text = "Validate your planned duration and download complete pre-production packs with zero billing.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StudioDropdownField(
                    label = "Target Ratio",
                    selectedText = targetRatio.label,
                    items = listOf(
                        VideoAspectRatio.VERTICAL_9_16,
                        VideoAspectRatio.LANDSCAPE_16_9,
                        VideoAspectRatio.SQUARE_1_1
                    ),
                    itemLabel = { "${it.label} (${it.description})" },
                    onItemSelected = { targetRatio = it },
                    modifier = Modifier.weight(1f)
                )
                StudioDropdownField(
                    label = "Target Resolution",
                    selectedText = targetResolution.label,
                    items = VideoResolutionTarget.entries,
                    itemLabel = { it.label },
                    onItemSelected = { targetResolution = it },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(12.dp))

            val durationValid = totalSceneSeconds > 0
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (durationValid) StatusSuccess.copy(alpha = 0.10f) else CinemaAmber.copy(alpha = 0.10f),
                border = BorderStroke(
                    1.dp,
                    if (durationValid) StatusSuccess.copy(alpha = 0.35f) else CinemaAmber.copy(alpha = 0.35f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = if (durationValid) Icons.Outlined.CheckCircle else Icons.Outlined.WarningAmber,
                        contentDescription = null,
                        tint = if (durationValid) StatusSuccess else CinemaAmber,
                        modifier = Modifier.size(20.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (durationValid) {
                                "Planned Film Duration: ${DurationAllocator.formatClock(totalSceneSeconds)} (${totalSceneSeconds}s exact)"
                            } else {
                                "No scenes scheduled yet"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Spec: ${targetResolution.label} • ${targetRatio.label} • Audio Mix: V ${(project.audioPlan.voiceVolume * 100).toInt()}% / M ${(project.audioPlan.musicVolume * 100).toInt()}% / SFX ${(project.audioPlan.sfxVolume * 100).toInt()}%",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Pre-Production Checklist
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Text("Pre-Production Checklist", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(10.dp))
            ChecklistRow("Screenplay Written", project.storyContent.isNotBlank())
            ChecklistRow("Characters Locked (${project.attachedCharacterIds.size})", project.attachedCharacterIds.isNotEmpty())
            ChecklistRow("Scenes Broken Down (${project.scenes.size})", project.scenes.isNotEmpty())
            ChecklistRow("Image Prompts Ready ($imagePromptCount / ${project.scenes.size})", imagePromptCount > 0)
            ChecklistRow("Hindi / Local Dialogue (${project.dialogues.size} lines)", project.dialogues.isNotEmpty())
            ChecklistRow("BGM & SFX Cue Sheet", hasAudioPlan)
            ChecklistRow("Seedance 2.5 Video Prompts (${project.videoPrompts.size})", project.videoPrompts.isNotEmpty())
        }

        // Real Free On-Device Downloads
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Text("Download & Share (100% Free)", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                GradientPrimaryButton(
                    text = "Download Full Prompt Pack (.txt)",
                    onClick = { onExportTxt("${project.title}_dossier.txt", exportText) },
                    icon = Icons.Outlined.Description,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "export_dossier_txt_button"
                )
                OutlinedButton(
                    onClick = {
                        val json = project.toJsonManifest(characters, targetRatio, targetResolution)
                        onExportTxt("${project.title}_manifest.json.txt", json)
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("export_manifest_json_button")
                ) {
                    Icon(Icons.Outlined.DataObject, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Download Structured Manifest (.json)")
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { sharePlainText(context, project.title, exportText) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Outlined.Share, null, Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Share")
                    }
                    OutlinedButton(
                        onClick = onOpenAnimatic,
                        enabled = project.scenes.isNotEmpty(),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Outlined.PlayArrow, null, Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Voice Preview")
                    }
                }
            }
        }

        // Honest Pre-Production Notice
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = ElectricBlue.copy(alpha = 0.08f),
            border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.25f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(ElectricBlue.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Outlined.Info, null, tint = ElectricBlue, modifier = Modifier.size(18.dp))
                }
                Text(
                    text = "No fake rendering or paid billing here: Download your exact prompts & voice-over script and paste them directly into any free image or video generator of your choice.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ChecklistRow(label: String, done: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = if (done) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
            contentDescription = null,
            tint = if (done) StatusSuccess else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = if (done) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

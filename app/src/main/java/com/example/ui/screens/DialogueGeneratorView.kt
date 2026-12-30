package com.example.ui.screens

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
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.StudioVoiceReader
import com.example.core.sharePlainText
import com.example.data.ai.DialogueGenerationRequest
import com.example.data.model.CharacterProfile
import com.example.data.model.DialogueLine
import com.example.data.model.FilmProject
import com.example.data.model.NarratorPreset
import com.example.data.model.StoryLanguage
import com.example.data.model.StudioSettings
import com.example.ui.AiTaskState
import com.example.ui.components.AiErrorBanner
import com.example.ui.components.CharacterSelectorChips
import com.example.ui.components.CopyExportActionBar
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.StudioDropdownField
import com.example.ui.components.copyToClipboard
import com.example.ui.components.studioTextFieldColors
import com.example.ui.theme.CinemaOrange
import com.example.ui.theme.DevanagariFontFamily

@Composable
fun DialogueGeneratorView(
    settings: StudioSettings,
    projects: List<FilmProject>,
    characters: List<CharacterProfile>,
    activeProject: FilmProject?,
    dialogueState: AiTaskState<List<DialogueLine>>,
    voiceReader: StudioVoiceReader,
    onGenerate: (DialogueGenerationRequest) -> Unit,
    onUpdateDialogue: (DialogueLine) -> Unit,
    onSaveDialoguesToProject: (String, List<DialogueLine>) -> Unit,
    onExportTxt: (String, String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val isSpeaking by voiceReader.isSpeaking.collectAsStateWithLifecycle()
    val activeUtteranceId by voiceReader.activeUtteranceId.collectAsStateWithLifecycle()

    var selectedProjectId by remember(activeProject?.id) { mutableStateOf(activeProject?.id) }
    var title by remember(activeProject?.id) { mutableStateOf(activeProject?.title ?: "") }
    var language by remember(activeProject?.id, settings.defaultLanguage) {
        mutableStateOf(activeProject?.language ?: StoryLanguage.HINDI)
    }
    var sceneCount by remember { mutableStateOf("3") }
    var tone by remember { mutableStateOf("Intense, cinematic, emotionally raw") }
    var includeNarrator by remember { mutableStateOf(true) }
    var narratorPreset by remember { mutableStateOf(NarratorPreset.DEEP_CINEMATIC) }
    var storyContext by remember(activeProject?.id) {
        mutableStateOf(activeProject?.storyContent?.take(1800) ?: "")
    }
    var selectedCastIds by remember(activeProject?.id) {
        mutableStateOf(activeProject?.attachedCharacterIds?.toSet() ?: emptySet())
    }

    val triggerGenerate = {
        val cast = characters.filter { it.id in selectedCastIds }
        onGenerate(
            DialogueGenerationRequest(
                title = title.trim().ifBlank { "Hindi Dialogue Script" },
                storyContext = storyContext.trim().ifBlank {
                    "Create dramatic suspenseful dialogue with gripping emotional rhythm."
                },
                sceneCount = sceneCount.toIntOrNull()?.coerceIn(1, 10) ?: 3,
                tone = tone.trim().ifBlank { "Dramatic cinematic" },
                includeNarrator = includeNarrator,
                cast = cast,
                language = language
            )
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Hindi Dialogue Generator",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Natural Devanagari script with built-in voice table-read, emotion cues, tone & continuity.",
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
                    label = { Text("Script Title") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = studioTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StudioDropdownField(
                        label = "Script Language",
                        selectedText = language.displayName,
                        items = StoryLanguage.entries,
                        itemLabel = { it.displayName },
                        onItemSelected = { language = it },
                        modifier = Modifier.weight(1.3f)
                    )
                    OutlinedTextField(
                        value = sceneCount,
                        onValueChange = { sceneCount = it.filter(Char::isDigit) },
                        label = { Text("Scenes") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = studioTextFieldColors(),
                        modifier = Modifier.weight(0.7f)
                    )
                }

                OutlinedTextField(
                    value = tone,
                    onValueChange = { tone = it },
                    label = { Text("Emotional Expression & Voice Tone") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = studioTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Include Narrator Dialogue", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "Adds dramatic sutra-dhar narration between scenes",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = includeNarrator,
                        onCheckedChange = { includeNarrator = it }
                    )
                }

                StudioDropdownField(
                    label = "Voice Studio Narrator Preset",
                    selectedText = narratorPreset.label,
                    items = NarratorPreset.entries.filter { it != NarratorPreset.NONE },
                    itemLabel = { it.label },
                    onItemSelected = { narratorPreset = it }
                )

                OutlinedTextField(
                    value = storyContext,
                    onValueChange = { storyContext = it },
                    label = { Text("Scene / Conflict Summary") },
                    placeholder = { Text("Describe the moment, characters, and tension...") },
                    minLines = 3,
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
                    text = if (dialogueState is AiTaskState.Loading) "Writing Dialogues..." else "Generate Dialogue Script",
                    onClick = triggerGenerate,
                    icon = Icons.Outlined.RecordVoiceOver,
                    loading = dialogueState is AiTaskState.Loading,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "generate_dialogue_button"
                )
            }
        }

        when (dialogueState) {
            is AiTaskState.Idle, is AiTaskState.Streaming -> Unit
            is AiTaskState.Loading -> {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Crafting natural spoken lines & voice cues...", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(10.dp))
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
            }
            is AiTaskState.Error -> {
                AiErrorBanner(message = dialogueState.message, onRetry = triggerGenerate)
            }
            is AiTaskState.Success -> {
                val lines = dialogueState.data
                val allText = remember(lines) { lines.joinToString("\n\n") { it.toCopyText() } }

                GradientPrimaryButton(
                    text = if (isSpeaking) "Stop Table-Read" else "Table-Read All Lines (${language.displayName})",
                    onClick = {
                        if (isSpeaking) {
                            voiceReader.stop()
                        } else {
                            val speakerPitches = listOf(1.0f, 1.12f, 0.94f, 1.20f)
                            val speakerMap = lines.filterNot { it.isNarrator }
                                .map { it.speaker }
                                .distinct()
                                .mapIndexed { idx, name -> name to speakerPitches[idx % speakerPitches.size] }
                                .toMap()
                            voiceReader.speakCustomSequence(
                                lines = lines.map { line ->
                                    if (line.isNarrator) {
                                        StudioVoiceReader.VoiceReadLine(
                                            id = line.id,
                                            text = line.textDevanagari,
                                            isNarrator = true,
                                            pitch = narratorPreset.voicePitch,
                                            rate = narratorPreset.voiceRate
                                        )
                                    } else {
                                        StudioVoiceReader.VoiceReadLine(
                                            id = line.id,
                                            text = line.textDevanagari,
                                            isNarrator = false,
                                            pitch = speakerMap[line.speaker] ?: 1.0f,
                                            rate = 0.96f
                                        )
                                    }
                                },
                                languageDisplayName = language.displayName
                            )
                        }
                    },
                    icon = if (isSpeaking) Icons.Outlined.Stop else Icons.Outlined.PlayArrow,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "table_read_all_button"
                )

                CopyExportActionBar(
                    onCopyAll = {
                        copyToClipboard(context, "Dialogue Script", allText)
                        onShowMessage("All ${lines.size} dialogue lines copied")
                    },
                    onShare = {
                        sharePlainText(context, "${title.ifBlank { "Dialogue" }} Script", allText)
                    },
                    onExportTxt = {
                        onExportTxt("${title.ifBlank { "dialogue" }}_script", allText)
                    },
                    onSaveToProject = selectedProjectId?.let { pid ->
                        { onSaveDialoguesToProject(pid, lines) }
                    },
                    saveLabel = "Save Dialogues"
                )

                lines.forEach { line ->
                    val isPlayingThis = isSpeaking && activeUtteranceId == line.id
                    DialogueOutputCard(
                        line = line,
                        isDevanagari = language.isDevanagari,
                        isPlaying = isPlayingThis,
                        onTogglePlay = {
                            if (isPlayingThis) {
                                voiceReader.stop()
                            } else {
                                voiceReader.speakSingle(
                                    lineId = line.id,
                                    text = line.textDevanagari,
                                    languageDisplayName = language.displayName,
                                    isNarrator = line.isNarrator,
                                    pitchOverride = if (line.isNarrator) narratorPreset.voicePitch else null,
                                    rateOverride = if (line.isNarrator) narratorPreset.voiceRate else null
                                )
                            }
                        },
                        onTextChange = { updatedText ->
                            onUpdateDialogue(line.copy(textDevanagari = updatedText))
                        },
                        onCopy = {
                            copyToClipboard(context, line.speaker, line.toCopyText())
                            onShowMessage("${line.speaker}'s line copied")
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun DialogueOutputCard(
    line: DialogueLine,
    isDevanagari: Boolean,
    isPlaying: Boolean,
    onTogglePlay: () -> Unit,
    onTextChange: (String) -> Unit,
    onCopy: () -> Unit
) {
    val badgeColor = if (line.isNarrator) CinemaOrange else MaterialTheme.colorScheme.secondary
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        borderColor = if (isPlaying) MaterialTheme.colorScheme.secondary else badgeColor.copy(alpha = 0.28f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = badgeColor.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = if (line.isNarrator) "NARRATOR" else line.speaker.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = badgeColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = "SC ${line.sceneNumber}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row {
                IconButton(onClick = onTogglePlay) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Outlined.Stop else Icons.Outlined.PlayArrow,
                        contentDescription = if (isPlaying) "Stop line" else "Play line aloud",
                        tint = if (isPlaying) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(22.dp)
                    )
                }
                IconButton(onClick = onCopy) {
                    Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy dialogue line", Modifier.size(20.dp))
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = line.textDevanagari,
            onValueChange = onTextChange,
            label = { Text(if (line.emotion.isNotBlank()) "Emotion: ${line.emotion}" else "Dialogue") },
            minLines = 2,
            textStyle = if (isDevanagari) {
                MaterialTheme.typography.bodyLarge.copy(fontFamily = DevanagariFontFamily)
            } else {
                MaterialTheme.typography.bodyLarge
            },
            shape = RoundedCornerShape(12.dp),
            colors = studioTextFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )
        if (line.voiceTone.isNotBlank()) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Voice Tone: ${line.voiceTone}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
        if (line.continuityNote.isNotBlank()) {
            Text(
                text = "Continuity: ${line.continuityNote}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

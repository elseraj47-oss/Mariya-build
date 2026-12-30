package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ai.StoryGenerationRequest
import com.example.data.model.CharacterProfile
import com.example.data.model.FilmProject
import com.example.data.model.StoryCategory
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
import com.example.ui.theme.DevanagariFontFamily

@Composable
fun StoryGeneratorView(
    settings: StudioSettings,
    projects: List<FilmProject>,
    characters: List<CharacterProfile>,
    activeProject: FilmProject?,
    initialCategory: StoryCategory?,
    storyState: AiTaskState<String>,
    onGenerate: (StoryGenerationRequest) -> Unit,
    onUpdateEditableStory: (String) -> Unit,
    onSaveToProject: (
        title: String,
        category: StoryCategory,
        language: StoryLanguage,
        durationMinutes: Int,
        characterCount: Int,
        atmosphere: String,
        openingHook: String,
        endingStyle: String,
        narrationStyle: String,
        storyText: String,
        attachedCharacterIds: List<String>,
        existingProjectId: String?
    ) -> Unit,
    onExportTxt: (String, String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current

    var category by remember(initialCategory, activeProject?.id) {
        mutableStateOf(initialCategory ?: activeProject?.category ?: StoryCategory.SUPERNATURAL_HORROR)
    }
    var title by remember(activeProject?.id) { mutableStateOf(activeProject?.title ?: "") }
    var durationMinutes by remember(activeProject?.id) { mutableStateOf((activeProject?.durationMinutes ?: 5).toString()) }
    var characterCount by remember(activeProject?.id) { mutableStateOf((activeProject?.characterCount ?: 3).toString()) }
    var language by remember(activeProject?.id, settings.defaultLanguage) {
        mutableStateOf(activeProject?.language ?: settings.defaultLanguage)
    }
    var atmosphere by remember(activeProject?.id, category) {
        mutableStateOf(activeProject?.atmosphere ?: category.defaultAtmosphere)
    }
    var openingHook by remember(activeProject?.id) {
        mutableStateOf(activeProject?.openingHook ?: "Terrifying cold open with a sudden unanswered whisper")
    }
    var endingStyle by remember(activeProject?.id) {
        mutableStateOf(activeProject?.endingStyle ?: "Haunting revelation & cliffhanger")
    }
    var narrationStyle by remember(activeProject?.id) {
        mutableStateOf(activeProject?.narrationStyle ?: "Deep cinematic narrator with dramatic pauses")
    }
    var extraNotes by remember { mutableStateOf("") }
    var selectedCastIds by remember(activeProject?.id) {
        mutableStateOf(activeProject?.attachedCharacterIds?.toSet() ?: emptySet())
    }
    var targetProjectId by remember(activeProject?.id) { mutableStateOf(activeProject?.id) }

    val triggerGenerate = {
        val cast = characters.filter { it.id in selectedCastIds }
        onGenerate(
            StoryGenerationRequest(
                title = title.trim(),
                category = category,
                durationMinutes = durationMinutes.toIntOrNull()?.coerceIn(1, 180) ?: 5,
                characterCount = characterCount.toIntOrNull()?.coerceIn(1, 20) ?: 3,
                language = language,
                atmosphere = atmosphere.trim().ifBlank { category.defaultAtmosphere },
                openingHook = openingHook.trim(),
                endingStyle = endingStyle.trim(),
                narrationStyle = narrationStyle.trim(),
                cast = cast,
                extraNotes = extraNotes.trim()
            )
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "AI Story Generator",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "16 curated horror, thriller, drama & Indian mythology genres generated locally for free.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(14.dp))

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                StudioDropdownField(
                    label = "Story Category (16 Genres)",
                    selectedText = category.displayName,
                    items = StoryCategory.entries,
                    itemLabel = { it.displayName },
                    onItemSelected = {
                        category = it
                        atmosphere = it.defaultAtmosphere
                    }
                )

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Story Title") },
                    placeholder = { Text("e.g., Bhangarh Ki Akhiri Raat") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = studioTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = durationMinutes,
                        onValueChange = { durationMinutes = it.filter(Char::isDigit) },
                        label = { Text("Duration (min)") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = studioTextFieldColors(),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = characterCount,
                        onValueChange = { characterCount = it.filter(Char::isDigit) },
                        label = { Text("Characters") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = studioTextFieldColors(),
                        modifier = Modifier.weight(1f)
                    )
                }

                StudioDropdownField(
                    label = "Language",
                    selectedText = language.displayName,
                    items = StoryLanguage.entries,
                    itemLabel = { it.displayName },
                    onItemSelected = { language = it }
                )

                OutlinedTextField(
                    value = atmosphere,
                    onValueChange = { atmosphere = it },
                    label = { Text("Story Atmosphere") },
                    shape = RoundedCornerShape(14.dp),
                    colors = studioTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = openingHook,
                    onValueChange = { openingHook = it },
                    label = { Text("Opening Hook") },
                    shape = RoundedCornerShape(14.dp),
                    colors = studioTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = endingStyle,
                    onValueChange = { endingStyle = it },
                    label = { Text("Story Ending") },
                    shape = RoundedCornerShape(14.dp),
                    colors = studioTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = narrationStyle,
                    onValueChange = { narrationStyle = it },
                    label = { Text("Narration Style") },
                    shape = RoundedCornerShape(14.dp),
                    colors = studioTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = extraNotes,
                    onValueChange = { extraNotes = it },
                    label = { Text("Plot Twist / Director Notes (Optional)") },
                    minLines = 2,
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

                if (projects.isNotEmpty()) {
                    StudioDropdownField(
                        label = "Save Target Project",
                        selectedText = projects.find { it.id == targetProjectId }?.title ?: "Create New Project",
                        items = listOf<FilmProject?>(null) + projects,
                        itemLabel = { it?.title ?: "Create New Project" },
                        onItemSelected = { targetProjectId = it?.id }
                    )
                }

                GradientPrimaryButton(
                    text = if (storyState is AiTaskState.Loading || storyState is AiTaskState.Streaming) {
                        "Writing Screenplay..."
                    } else {
                        "Generate Cinematic Story"
                    },
                    onClick = triggerGenerate,
                    icon = Icons.Outlined.AutoAwesome,
                    loading = storyState is AiTaskState.Loading,
                    enabled = storyState !is AiTaskState.Streaming,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "generate_story_button"
                )
            }
        }

        when (storyState) {
            is AiTaskState.Idle -> Unit
            is AiTaskState.Loading -> {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Directing opening hook and character arcs...", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(10.dp))
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
            }
            is AiTaskState.Streaming -> {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "LIVE DRAFT STREAMING...",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = storyState.partialText,
                        style = if (language.isDevanagari) {
                            MaterialTheme.typography.bodyLarge.copy(fontFamily = DevanagariFontFamily)
                        } else {
                            MaterialTheme.typography.bodyLarge
                        },
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            is AiTaskState.Error -> {
                AiErrorBanner(message = storyState.message, onRetry = triggerGenerate)
            }
            is AiTaskState.Success -> {
                val outputText = storyState.data
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Generated Story Script",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        TextButton(onClick = {
                            copyToClipboard(context, title.ifBlank { "Story" }, outputText)
                            onShowMessage("Story copied to clipboard")
                        }) {
                            Icon(Icons.Outlined.ContentCopy, null, Modifier.size(16.dp))
                            Spacer(Modifier.size(4.dp))
                            Text("Copy")
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(
                        value = outputText,
                        onValueChange = onUpdateEditableStory,
                        label = { Text("Edit Script Freely") },
                        minLines = 12,
                        textStyle = if (language.isDevanagari) {
                            MaterialTheme.typography.bodyLarge.copy(fontFamily = DevanagariFontFamily)
                        } else {
                            MaterialTheme.typography.bodyLarge
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = studioTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(12.dp))
                    CopyExportActionBar(
                        onCopyAll = {
                            copyToClipboard(context, title.ifBlank { "Mariya Story" }, outputText)
                            onShowMessage("Story copied to clipboard")
                        },
                        onExportTxt = {
                            onExportTxt(title.ifBlank { category.displayName }, outputText)
                        },
                        onSaveToProject = {
                            onSaveToProject(
                                title.ifBlank { "Untitled ${category.displayName}" },
                                category,
                                language,
                                durationMinutes.toIntOrNull()?.coerceIn(1, 180) ?: 5,
                                characterCount.toIntOrNull()?.coerceIn(1, 20) ?: 3,
                                atmosphere,
                                openingHook,
                                endingStyle,
                                narrationStyle,
                                outputText,
                                selectedCastIds.toList(),
                                targetProjectId
                            )
                        },
                        saveLabel = if (targetProjectId != null) "Save to Project" else "Create Project"
                    )
                }
            }
        }
    }
}

package com.example.ui.screens

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.MovieCreation
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.core.StudioVoiceReader
import com.example.data.ai.DialogueGenerationRequest
import com.example.data.ai.SceneGenerationRequest
import com.example.data.ai.StoryGenerationRequest
import com.example.data.ai.VideoPromptGenerationRequest
import com.example.data.model.CharacterProfile
import com.example.data.model.CompleteFilmRequest
import com.example.data.model.DialogueLine
import com.example.data.model.FilmProject
import com.example.data.model.PipelineStageItem
import com.example.data.model.SceneItem
import com.example.data.model.StoryCategory
import com.example.data.model.StoryLanguage
import com.example.data.model.StudioSettings
import com.example.data.model.VideoPromptItem
import com.example.ui.AiTaskState

@Composable
fun AiStudioHubScreen(
    activeTab: StudioToolTab,
    onSelectTab: (StudioToolTab) -> Unit,
    settings: StudioSettings,
    projects: List<FilmProject>,
    characters: List<CharacterProfile>,
    activeProject: FilmProject?,
    initialStoryCategory: StoryCategory?,
    pipelineRunning: Boolean,
    pipelineStages: List<PipelineStageItem>,
    pipelineCreatedProjectId: String?,
    storyState: AiTaskState<String>,
    sceneState: AiTaskState<List<SceneItem>>,
    dialogueState: AiTaskState<List<DialogueLine>>,
    videoPromptState: AiTaskState<List<VideoPromptItem>>,
    voiceReader: StudioVoiceReader,
    onStartPipeline: (CompleteFilmRequest) -> Unit,
    onOpenCreatedProject: (String) -> Unit,
    onGenerateStory: (StoryGenerationRequest) -> Unit,
    onUpdateEditableStory: (String) -> Unit,
    onSaveStoryToProject: (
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
    onGenerateScenes: (SceneGenerationRequest) -> Unit,
    onUpdateScene: (SceneItem) -> Unit,
    onSaveScenesToProject: (String, List<SceneItem>) -> Unit,
    onGenerateDialogues: (DialogueGenerationRequest) -> Unit,
    onUpdateDialogue: (DialogueLine) -> Unit,
    onSaveDialoguesToProject: (String, List<DialogueLine>) -> Unit,
    onGenerateVideoPrompts: (VideoPromptGenerationRequest) -> Unit,
    onUpdateVideoPrompt: (VideoPromptItem) -> Unit,
    onSaveVideoPromptsToProject: (String, List<VideoPromptItem>) -> Unit,
    onExportTxt: (String, String) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Free Pre-Production Tools",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StudioToolTab.entries.forEach { tab ->
                        val icon = when (tab) {
                            StudioToolTab.COMPLETE_FILM -> Icons.Outlined.AutoAwesome
                            StudioToolTab.STORY -> Icons.Outlined.AutoStories
                            StudioToolTab.SCENES -> Icons.Outlined.MovieCreation
                            StudioToolTab.DIALOGUE -> Icons.Outlined.RecordVoiceOver
                            StudioToolTab.VIDEO_PROMPTS -> Icons.Outlined.Videocam
                        }
                        FilterChip(
                            selected = activeTab == tab,
                            onClick = { onSelectTab(tab) },
                            leadingIcon = { Icon(icon, null, Modifier.size(16.dp)) },
                            label = { Text(tab.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            modifier = Modifier.testTag("studio_tab_${tab.name.lowercase()}")
                        )
                    }
                }
            }
        }

        item {
            Crossfade(targetState = activeTab, label = "StudioToolTab") { tab ->
                when (tab) {
                    StudioToolTab.COMPLETE_FILM -> CompleteFilmGeneratorView(
                        settings = settings,
                        isRunning = pipelineRunning,
                        stages = pipelineStages,
                        createdProjectId = pipelineCreatedProjectId,
                        onStartPipeline = onStartPipeline,
                        onOpenCreatedProject = onOpenCreatedProject
                    )
                    StudioToolTab.STORY -> StoryGeneratorView(
                        settings = settings,
                        projects = projects,
                        characters = characters,
                        activeProject = activeProject,
                        initialCategory = initialStoryCategory,
                        storyState = storyState,
                        onGenerate = onGenerateStory,
                        onUpdateEditableStory = onUpdateEditableStory,
                        onSaveToProject = onSaveStoryToProject,
                        onExportTxt = onExportTxt,
                        onShowMessage = onShowMessage
                    )
                    StudioToolTab.SCENES -> SceneGeneratorView(
                        settings = settings,
                        projects = projects,
                        characters = characters,
                        activeProject = activeProject,
                        sceneState = sceneState,
                        voiceReader = voiceReader,
                        onGenerate = onGenerateScenes,
                        onUpdateScene = onUpdateScene,
                        onSaveScenesToProject = onSaveScenesToProject,
                        onExportTxt = onExportTxt,
                        onShowMessage = onShowMessage
                    )
                    StudioToolTab.DIALOGUE -> DialogueGeneratorView(
                        settings = settings,
                        projects = projects,
                        characters = characters,
                        activeProject = activeProject,
                        dialogueState = dialogueState,
                        voiceReader = voiceReader,
                        onGenerate = onGenerateDialogues,
                        onUpdateDialogue = onUpdateDialogue,
                        onSaveDialoguesToProject = onSaveDialoguesToProject,
                        onExportTxt = onExportTxt,
                        onShowMessage = onShowMessage
                    )
                    StudioToolTab.VIDEO_PROMPTS -> VideoPromptGeneratorView(
                        settings = settings,
                        projects = projects,
                        characters = characters,
                        activeProject = activeProject,
                        videoPromptState = videoPromptState,
                        onGenerate = onGenerateVideoPrompts,
                        onUpdatePrompt = onUpdateVideoPrompt,
                        onSavePromptsToProject = onSaveVideoPromptsToProject,
                        onExportTxt = onExportTxt,
                        onShowMessage = onShowMessage
                    )
                }
            }
        }

        item { Spacer(Modifier.height(24.dp)) }
    }
}

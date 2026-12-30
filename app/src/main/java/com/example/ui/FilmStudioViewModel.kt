package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.FilmStudioRepository
import com.example.data.ai.AiFilmRepository
import com.example.data.ai.DialogueGenerationRequest
import com.example.data.ai.SceneGenerationRequest
import com.example.data.ai.StoryGenerationRequest
import com.example.data.ai.VideoPromptGenerationRequest
import com.example.data.model.AudioPlan
import com.example.data.model.CharacterProfile
import com.example.data.model.CompleteFilmRequest
import com.example.data.model.DialogueLine
import com.example.data.model.DurationAllocator
import com.example.data.model.FilmProject
import com.example.data.model.MusicMoodOption
import com.example.data.model.NarratorPreset
import com.example.data.model.PipelineStageItem
import com.example.data.model.PipelineStageStatus
import com.example.data.model.SceneDurationOption
import com.example.data.model.SceneItem
import com.example.data.model.StoryCategory
import com.example.data.model.StoryLanguage
import com.example.data.model.StudioSettings
import com.example.data.model.VideoAspectRatio
import com.example.data.model.VideoPromptItem
import com.example.data.model.VideoPromptPlatform
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

private const val TAG = "FilmStudioViewModel"

sealed interface AiTaskState<out T> {
    data object Idle : AiTaskState<Nothing>
    data object Loading : AiTaskState<Nothing>
    data class Streaming(val partialText: String) : AiTaskState<Nothing>
    data class Success<T>(val data: T) : AiTaskState<T>
    data class Error(val message: String) : AiTaskState<Nothing>
}

class FilmStudioViewModel(
    private val repository: FilmStudioRepository,
    private val aiRepository: AiFilmRepository
) : ViewModel() {

    val projects: StateFlow<List<FilmProject>> = repository.projects.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val characters: StateFlow<List<CharacterProfile>> = repository.characters.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val settings: StateFlow<StudioSettings> = repository.settings.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = StudioSettings()
    )

    private val _selectedProjectId = MutableStateFlow<String?>(null)
    val selectedProjectId: StateFlow<String?> = _selectedProjectId.asStateFlow()

    private val _storyState = MutableStateFlow<AiTaskState<String>>(AiTaskState.Idle)
    val storyState: StateFlow<AiTaskState<String>> = _storyState.asStateFlow()

    private val _sceneState = MutableStateFlow<AiTaskState<List<SceneItem>>>(AiTaskState.Idle)
    val sceneState: StateFlow<AiTaskState<List<SceneItem>>> = _sceneState.asStateFlow()

    private val _dialogueState = MutableStateFlow<AiTaskState<List<DialogueLine>>>(AiTaskState.Idle)
    val dialogueState: StateFlow<AiTaskState<List<DialogueLine>>> = _dialogueState.asStateFlow()

    private val _videoPromptState = MutableStateFlow<AiTaskState<List<VideoPromptItem>>>(AiTaskState.Idle)
    val videoPromptState: StateFlow<AiTaskState<List<VideoPromptItem>>> = _videoPromptState.asStateFlow()

    private val _characterEnhanceState = MutableStateFlow<AiTaskState<CharacterProfile>>(AiTaskState.Idle)
    val characterEnhanceState: StateFlow<AiTaskState<CharacterProfile>> = _characterEnhanceState.asStateFlow()

    private val _audioPlanState = MutableStateFlow<AiTaskState<AudioPlan>>(AiTaskState.Idle)
    val audioPlanState: StateFlow<AiTaskState<AudioPlan>> = _audioPlanState.asStateFlow()

    private val _pipelineRunning = MutableStateFlow(false)
    val pipelineRunning: StateFlow<Boolean> = _pipelineRunning.asStateFlow()

    private val _pipelineStages = MutableStateFlow(PipelineStageItem.initialFourteenStages())
    val pipelineStages: StateFlow<List<PipelineStageItem>> = _pipelineStages.asStateFlow()

    private val _pipelineCreatedProjectId = MutableStateFlow<String?>(null)
    val pipelineCreatedProjectId: StateFlow<String?> = _pipelineCreatedProjectId.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _pendingExport = MutableStateFlow<Pair<String, String>?>(null)
    val pendingExport: StateFlow<Pair<String, String>?> = _pendingExport.asStateFlow()

    fun selectActiveProject(id: String?) {
        _selectedProjectId.value = id
    }

    fun showMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    fun clearMessage() {
        _snackbarMessage.value = null
    }

    fun requestTxtExport(fileName: String, content: String) {
        val safeName = fileName.replace(Regex("[^a-zA-Z0-9._-]"), "_").ifBlank { "mariya_export" }
        val finalName = if (safeName.endsWith(".txt")) safeName else "$safeName.txt"
        _pendingExport.value = finalName to content
    }

    fun consumePendingExport() {
        _pendingExport.value = null
    }

    // --- Project CRUD ---

    fun createProject(
        title: String,
        category: StoryCategory,
        language: StoryLanguage,
        durationMinutes: Int,
        characterCount: Int,
        atmosphere: String,
        openingHook: String,
        endingStyle: String,
        narrationStyle: String,
        storyContent: String = "",
        attachedCharacterIds: List<String> = emptyList(),
        onCreated: ((FilmProject) -> Unit)? = null
    ) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val project = FilmProject(
                id = UUID.randomUUID().toString(),
                title = title.trim().ifBlank { "Untitled ${category.displayName}" },
                category = category,
                language = language,
                durationMinutes = durationMinutes.coerceIn(1, 180),
                characterCount = characterCount.coerceIn(1, 20),
                atmosphere = atmosphere.ifBlank { category.defaultAtmosphere },
                openingHook = openingHook.ifBlank { "Dramatic Cold Open" },
                endingStyle = endingStyle.ifBlank { "Unforgettable Cliffhanger" },
                narrationStyle = narrationStyle.ifBlank { "Cinematic Third-Person" },
                storyContent = storyContent,
                attachedCharacterIds = attachedCharacterIds,
                createdAt = now,
                updatedAt = now
            )
            repository.saveProject(project)
            _selectedProjectId.value = project.id
            showMessage("Project \"${project.title}\" saved")
            onCreated?.invoke(project)
        }
    }

    fun updateProject(project: FilmProject, toast: String? = "Project saved") {
        viewModelScope.launch {
            repository.saveProject(project)
            if (toast != null) showMessage(toast)
        }
    }

    fun duplicateProject(project: FilmProject) {
        viewModelScope.launch {
            val copy = repository.duplicateProject(project)
            showMessage("Duplicated as \"${copy.title}\"")
        }
    }

    fun deleteProject(id: String) {
        viewModelScope.launch {
            repository.deleteProject(id)
            if (_selectedProjectId.value == id) _selectedProjectId.value = null
            showMessage("Project deleted")
        }
    }

    // --- Character CRUD ---

    fun saveCharacter(character: CharacterProfile, toast: String = "Character saved to library") {
        viewModelScope.launch {
            repository.saveCharacter(character)
            showMessage(toast)
        }
    }

    fun deleteCharacter(id: String) {
        viewModelScope.launch {
            repository.deleteCharacter(id)
            showMessage("Character removed")
        }
    }

    fun clearAllData() {
        viewModelScope.launch {
            repository.clearAllProjectData()
            _selectedProjectId.value = null
            _storyState.value = AiTaskState.Idle
            _sceneState.value = AiTaskState.Idle
            _dialogueState.value = AiTaskState.Idle
            _videoPromptState.value = AiTaskState.Idle
            _audioPlanState.value = AiTaskState.Idle
            _pipelineCreatedProjectId.value = null
            _pipelineStages.value = PipelineStageItem.initialFourteenStages()
            showMessage("All local projects and characters cleared")
        }
    }

    // --- Settings ---

    fun updateTheme(themeId: String) = viewModelScope.launch { repository.updateTheme(themeId) }
    fun updateDefaultLanguage(language: StoryLanguage) = viewModelScope.launch { repository.updateLanguage(language) }
    fun updateDefaultVideoRatio(ratio: VideoAspectRatio) = viewModelScope.launch { repository.updateVideoRatio(ratio) }
    fun updateDefaultSceneDuration(duration: SceneDurationOption) = viewModelScope.launch { repository.updateSceneDuration(duration) }
    fun updateDefaultPromptStyle(platform: VideoPromptPlatform) = viewModelScope.launch { repository.updatePromptStyle(platform) }

    // --- Free On-Device Pre-Production Generators ---

    fun generateStory(request: StoryGenerationRequest) {
        viewModelScope.launch {
            _storyState.value = AiTaskState.Loading
            try {
                val finalStory = aiRepository.generateStoryStream(request) { partial ->
                    if (partial.isNotBlank()) {
                        _storyState.value = AiTaskState.Streaming(partial)
                    }
                }
                _storyState.value = AiTaskState.Success(finalStory)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Story drafting failed", e)
                _storyState.value = AiTaskState.Error(e.localizedMessage ?: "Failed to build story.")
            }
        }
    }

    fun updateEditableStory(text: String) {
        _storyState.value = AiTaskState.Success(text)
    }

    fun saveStoryToProject(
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
    ) {
        viewModelScope.launch {
            val existing = existingProjectId?.let { id -> projects.value.find { it.id == id } }
            if (existing != null) {
                repository.saveProject(
                    existing.copy(
                        title = title.ifBlank { existing.title },
                        category = category,
                        language = language,
                        durationMinutes = durationMinutes,
                        characterCount = characterCount,
                        atmosphere = atmosphere,
                        openingHook = openingHook,
                        endingStyle = endingStyle,
                        narrationStyle = narrationStyle,
                        storyContent = storyText,
                        attachedCharacterIds = attachedCharacterIds.ifEmpty { existing.attachedCharacterIds }
                    )
                )
                showMessage("Story updated in \"${existing.title}\"")
            } else {
                createProject(
                    title = title,
                    category = category,
                    language = language,
                    durationMinutes = durationMinutes,
                    characterCount = characterCount,
                    atmosphere = atmosphere,
                    openingHook = openingHook,
                    endingStyle = endingStyle,
                    narrationStyle = narrationStyle,
                    storyContent = storyText,
                    attachedCharacterIds = attachedCharacterIds
                )
            }
        }
    }

    fun generateScenes(request: SceneGenerationRequest) {
        viewModelScope.launch {
            _sceneState.value = AiTaskState.Loading
            try {
                val scenes = aiRepository.generateScenes(request)
                _sceneState.value = AiTaskState.Success(scenes)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Scene generation failed", e)
                _sceneState.value = AiTaskState.Error(e.localizedMessage ?: "Failed to build scenes.")
            }
        }
    }

    fun updateSceneItem(updated: SceneItem) {
        val current = (_sceneState.value as? AiTaskState.Success)?.data ?: return
        _sceneState.value = AiTaskState.Success(current.map { if (it.id == updated.id) updated else it })
    }

    fun saveScenesToProject(projectId: String, scenes: List<SceneItem>) {
        viewModelScope.launch {
            val target = projects.value.find { it.id == projectId } ?: return@launch
            repository.saveProject(target.copy(scenes = scenes))
            showMessage("${scenes.size} scenes saved to \"${target.title}\"")
        }
    }

    fun generateDialogues(request: DialogueGenerationRequest) {
        viewModelScope.launch {
            _dialogueState.value = AiTaskState.Loading
            try {
                val lines = aiRepository.generateDialogues(request)
                _dialogueState.value = AiTaskState.Success(lines)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Dialogue generation failed", e)
                _dialogueState.value = AiTaskState.Error(e.localizedMessage ?: "Failed to build dialogue.")
            }
        }
    }

    fun updateDialogueLine(updated: DialogueLine) {
        val current = (_dialogueState.value as? AiTaskState.Success)?.data ?: return
        _dialogueState.value = AiTaskState.Success(current.map { if (it.id == updated.id) updated else it })
    }

    fun saveDialoguesToProject(projectId: String, lines: List<DialogueLine>) {
        viewModelScope.launch {
            val target = projects.value.find { it.id == projectId } ?: return@launch
            repository.saveProject(target.copy(dialogues = lines))
            showMessage("${lines.size} dialogue lines saved to \"${target.title}\"")
        }
    }

    fun generateVideoPrompts(request: VideoPromptGenerationRequest) {
        viewModelScope.launch {
            _videoPromptState.value = AiTaskState.Loading
            try {
                val prompts = aiRepository.generateVideoPrompts(request)
                _videoPromptState.value = AiTaskState.Success(prompts)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Video prompt generation failed", e)
                _videoPromptState.value = AiTaskState.Error(e.localizedMessage ?: "Failed to build video prompts.")
            }
        }
    }

    fun updateVideoPromptItem(updated: VideoPromptItem) {
        val current = (_videoPromptState.value as? AiTaskState.Success)?.data ?: return
        _videoPromptState.value = AiTaskState.Success(current.map { if (it.id == updated.id) updated else it })
    }

    fun saveVideoPromptsToProject(projectId: String, prompts: List<VideoPromptItem>) {
        viewModelScope.launch {
            val target = projects.value.find { it.id == projectId } ?: return@launch
            repository.saveProject(target.copy(videoPrompts = prompts))
            showMessage("${prompts.size} video prompts saved to \"${target.title}\"")
        }
    }

    fun enhanceCharacter(draft: CharacterProfile, genreHint: String) {
        viewModelScope.launch {
            _characterEnhanceState.value = AiTaskState.Loading
            try {
                val enriched = aiRepository.enhanceCharacterProfile(draft, genreHint)
                _characterEnhanceState.value = AiTaskState.Success(enriched)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Character description fill failed", e)
                _characterEnhanceState.value = AiTaskState.Error(e.localizedMessage ?: "Failed to fill character profile.")
            }
        }
    }

    fun clearCharacterEnhanceState() {
        _characterEnhanceState.value = AiTaskState.Idle
    }

    fun generateAudioPlanForProject(project: FilmProject, mood: MusicMoodOption) {
        viewModelScope.launch {
            _audioPlanState.value = AiTaskState.Loading
            try {
                val plan = aiRepository.generateAudioCuePlan(
                    title = project.title,
                    genre = project.category,
                    storyContext = project.storyContent.take(1200),
                    musicPreference = mood
                ).copy(
                    voiceVolume = project.audioPlan.voiceVolume,
                    musicVolume = project.audioPlan.musicVolume,
                    sfxVolume = project.audioPlan.sfxVolume
                )
                repository.saveProject(project.copy(audioPlan = plan))
                _audioPlanState.value = AiTaskState.Success(plan)
                showMessage("BGM & SFX cue sheet saved")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Audio plan failed", e)
                _audioPlanState.value = AiTaskState.Error(e.localizedMessage ?: "Failed to create audio cue sheet.")
            }
        }
    }

    // --- 100% Free Complete 1-Minute Film Pre-Production Pipeline ---

    private fun updateStage(index: Int, status: PipelineStageStatus, detail: String? = null) {
        _pipelineStages.value = _pipelineStages.value.map { stage ->
            if (stage.index == index) stage.copy(status = status, detail = detail ?: stage.detail) else stage
        }
    }

    fun runCompleteFilmPipeline(request: CompleteFilmRequest) {
        if (_pipelineRunning.value) return
        viewModelScope.launch {
            _pipelineRunning.value = true
            _pipelineCreatedProjectId.value = null
            _pipelineStages.value = PipelineStageItem.initialFourteenStages()

            val projectId = UUID.randomUUID().toString()
            val resolvedTitle = request.titleHint.trim().ifBlank {
                "${request.genre.displayName} Short (${request.duration.label})"
            }
            val now = System.currentTimeMillis()
            var workingProject = FilmProject(
                id = projectId,
                title = resolvedTitle,
                category = request.genre,
                language = request.language,
                durationMinutes = (request.duration.seconds / 60).coerceAtLeast(1),
                characterCount = request.characterCount.coerceIn(1, 6),
                atmosphere = "${request.genre.defaultAtmosphere} • ${request.visualStyle.label}",
                openingHook = "High-retention 3-second cold open",
                endingStyle = "Memorable cinematic impact",
                narrationStyle = request.narratorPreset.label,
                storyContent = "",
                createdAt = now,
                updatedAt = now
            )

            try {
                // Stages 1-3: Story, Script, Opening Hook
                val storyText = aiRepository.generateStoryStream(
                    StoryGenerationRequest(
                        title = resolvedTitle,
                        category = request.genre,
                        durationMinutes = (request.duration.seconds / 60).coerceAtLeast(1),
                        characterCount = request.characterCount.coerceIn(1, 6),
                        language = request.language,
                        atmosphere = "${request.genre.defaultAtmosphere} | ${request.visualStyle.label}",
                        openingHook = "High-retention first 3 seconds",
                        endingStyle = "Powerful cinematic impact",
                        narrationStyle = request.narratorPreset.label,
                        cast = emptyList(),
                        extraNotes = "CORE IDEA: ${request.storyIdea}"
                    )
                ) { }
                workingProject = workingProject.copy(storyContent = storyText)
                _storyState.value = AiTaskState.Success(storyText)
                updateStage(1, PipelineStageStatus.DONE, "Premise & arc created")
                updateStage(2, PipelineStageStatus.DONE, "Script ready (${request.language.displayName})")
                updateStage(3, PipelineStageStatus.DONE, "First 3s hook built in")

                // Stages 4-5: Character Creation & Consistency Lock
                val cast = aiRepository.generateCastForFilm(request, storyText)
                cast.forEach { repository.saveCharacter(it) }
                workingProject = workingProject.copy(
                    characterCount = cast.size,
                    attachedCharacterIds = cast.map { it.id }
                )
                updateStage(4, PipelineStageStatus.DONE, "${cast.size} character(s) created")
                updateStage(5, PipelineStageStatus.DONE, "Identity locked into every scene")

                // Stages 6-7: Sequential Storyboard (exact duration!) & Image Prompts
                val sceneCount = request.duration.recommendedScenes
                val allocatedSeconds = if (request.duration.seconds == 60 && sceneCount == 6) {
                    listOf(8, 10, 12, 10, 10, 10)
                } else {
                    DurationAllocator.distribute(request.duration.seconds, sceneCount)
                }
                val rawScenes = aiRepository.generateScenes(
                    SceneGenerationRequest(
                        title = resolvedTitle,
                        category = request.genre,
                        storyContext = storyText,
                        sceneCount = sceneCount,
                        duration = SceneDurationOption.TEN_SEC,
                        aspectRatio = request.aspectRatio,
                        language = request.language,
                        cast = cast
                    )
                )
                val exactScenes = rawScenes.mapIndexed { idx, scene ->
                    val sec = allocatedSeconds.getOrElse(idx) { allocatedSeconds.last() }
                    scene.copy(sceneNumber = idx + 1, duration = "${sec}s")
                }
                val actualTotal = exactScenes.sumOf { DurationAllocator.parseSceneSeconds(it.duration) }
                workingProject = workingProject.copy(scenes = exactScenes)
                _sceneState.value = AiTaskState.Success(exactScenes)
                updateStage(6, PipelineStageStatus.DONE, "${exactScenes.size} scenes = ${actualTotal}s exact")
                updateStage(7, PipelineStageStatus.DONE, "${exactScenes.size} cinematic image prompts ready")

                // Stage 8: Seedance 2.5 Video Prompts
                val sceneSummary = exactScenes.joinToString("\n") {
                    "Scene ${it.sceneNumber} (${it.duration}): ${it.title} — ${it.environment}. ${it.characterActions}."
                }
                val prompts = aiRepository.generateVideoPrompts(
                    VideoPromptGenerationRequest(
                        title = resolvedTitle,
                        storyOrSceneSummary = sceneSummary,
                        platform = VideoPromptPlatform.SEEDANCE_2_5,
                        aspectRatio = request.aspectRatio,
                        duration = SceneDurationOption.TEN_SEC,
                        shotCount = exactScenes.size,
                        cast = cast
                    )
                ).mapIndexed { idx, p ->
                    p.copy(sceneNumber = idx + 1, duration = exactScenes[idx].duration)
                }
                workingProject = workingProject.copy(videoPrompts = prompts)
                _videoPromptState.value = AiTaskState.Success(prompts)
                updateStage(8, PipelineStageStatus.DONE, "${prompts.size} Seedance 2.5 prompts locked")

                // Stages 9-10: Dialogue & Voice-Over Direction
                val dialogues = aiRepository.generateDialogues(
                    DialogueGenerationRequest(
                        title = resolvedTitle,
                        storyContext = sceneSummary,
                        sceneCount = exactScenes.size,
                        tone = request.dialogueStyle.label,
                        includeNarrator = request.narratorPreset != NarratorPreset.NONE,
                        cast = cast,
                        language = request.language
                    )
                )
                workingProject = workingProject.copy(dialogues = dialogues)
                _dialogueState.value = AiTaskState.Success(dialogues)
                updateStage(9, PipelineStageStatus.DONE, "${dialogues.size} ${request.language.displayName} lines")
                updateStage(10, PipelineStageStatus.DONE, "Voice cues + free device TTS ready")

                // Stages 11-12: BGM & SFX Plan
                val audioPlan = aiRepository.generateAudioCuePlan(
                    title = resolvedTitle,
                    genre = request.genre,
                    storyContext = sceneSummary,
                    musicPreference = request.musicPreference
                )
                workingProject = workingProject.copy(audioPlan = audioPlan)
                _audioPlanState.value = AiTaskState.Success(audioPlan)
                updateStage(11, PipelineStageStatus.DONE, "Royalty-free BGM cues saved")
                updateStage(12, PipelineStageStatus.DONE, "Scene-specific SFX plan saved")

                // Stages 13-14: Save locally & ready for export
                repository.saveProject(workingProject)
                _selectedProjectId.value = workingProject.id
                _pipelineCreatedProjectId.value = workingProject.id
                updateStage(13, PipelineStageStatus.DONE, "Saved on device • Exact ${actualTotal}s timeline")
                updateStage(14, PipelineStageStatus.DONE, "TXT / JSON export & preview ready")
                showMessage("Free ${actualTotal}s film pack saved for \"${workingProject.title}\"")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Film pre-production build failed", e)
                updateStage(1, PipelineStageStatus.ERROR, e.localizedMessage ?: "Build failed")
                showMessage("Failed: ${e.localizedMessage ?: "error"}")
            } finally {
                _pipelineRunning.value = false
            }
        }
    }

    class Factory(
        private val repository: FilmStudioRepository,
        private val aiRepository: AiFilmRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return FilmStudioViewModel(repository, aiRepository) as T
        }
    }
}

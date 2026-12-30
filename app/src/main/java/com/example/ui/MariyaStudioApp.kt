package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.StudioVoiceReader
import com.example.data.model.CategoryGroup
import com.example.data.model.StoryCategory
import com.example.ui.screens.AiStudioHubScreen
import com.example.ui.screens.CharactersScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.ProjectDetailScreen
import com.example.ui.screens.ProjectsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StudioToolTab
import com.example.ui.theme.LocalStudioTokens

private enum class TopDestination(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    DASHBOARD("Studio", Icons.Filled.Dashboard, Icons.Outlined.Dashboard, "nav_dashboard"),
    PROJECTS("Projects", Icons.Filled.Folder, Icons.Outlined.Folder, "nav_projects"),
    AI_TOOLS("Tools", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_ai_tools"),
    CAST("Cast", Icons.Filled.Group, Icons.Outlined.Group, "nav_cast"),
    SETTINGS("Settings", Icons.Filled.Settings, Icons.Outlined.Settings, "nav_settings")
}

@Composable
fun MariyaStudioApp(
    viewModel: FilmStudioViewModel
) {
    val context = LocalContext.current
    val tokens = LocalStudioTokens.current

    val projects by viewModel.projects.collectAsStateWithLifecycle()
    val characters by viewModel.characters.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val selectedProjectId by viewModel.selectedProjectId.collectAsStateWithLifecycle()
    val storyState by viewModel.storyState.collectAsStateWithLifecycle()
    val sceneState by viewModel.sceneState.collectAsStateWithLifecycle()
    val dialogueState by viewModel.dialogueState.collectAsStateWithLifecycle()
    val videoPromptState by viewModel.videoPromptState.collectAsStateWithLifecycle()
    val characterEnhanceState by viewModel.characterEnhanceState.collectAsStateWithLifecycle()
    val audioPlanState by viewModel.audioPlanState.collectAsStateWithLifecycle()
    val pipelineRunning by viewModel.pipelineRunning.collectAsStateWithLifecycle()
    val pipelineStages by viewModel.pipelineStages.collectAsStateWithLifecycle()
    val pipelineCreatedProjectId by viewModel.pipelineCreatedProjectId.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()
    val pendingExport by viewModel.pendingExport.collectAsStateWithLifecycle()

    val voiceReader = remember(context) { StudioVoiceReader(context) }
    val ttsStatus by voiceReader.statusMessage.collectAsStateWithLifecycle()

    DisposableEffect(voiceReader) {
        onDispose { voiceReader.release() }
    }

    LaunchedEffect(ttsStatus) {
        val status = ttsStatus
        if (status != null) {
            viewModel.showMessage(status)
            voiceReader.clearStatus()
        }
    }

    var currentDest by remember { mutableStateOf(TopDestination.DASHBOARD) }
    var activeStudioTab by remember { mutableStateOf(StudioToolTab.COMPLETE_FILM) }
    var projectFilter by remember { mutableStateOf(CategoryGroup.ALL) }
    var initialStoryCategory by remember { mutableStateOf<StoryCategory?>(null) }
    var openProjectDetailId by remember { mutableStateOf<String?>(null) }
    var showCreateProjectOnOpen by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }

    // Real Android TXT export via Storage Access Framework (zero extra permissions)
    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->
        val contentToWrite = pendingExport?.second
        if (uri != null && contentToWrite != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { stream ->
                    stream.write(contentToWrite.toByteArray(Charsets.UTF_8))
                }
            }.onSuccess {
                viewModel.showMessage("TXT file exported successfully")
            }.onFailure { err ->
                viewModel.showMessage("Export failed: ${err.localizedMessage ?: "unknown error"}")
            }
        }
        viewModel.consumePendingExport()
    }

    LaunchedEffect(pendingExport) {
        val pending = pendingExport
        if (pending != null) {
            exportLauncher.launch(pending.first)
        }
    }

    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessage()
        }
    }

    // Back navigation across custom top-level state switcher
    BackHandler(enabled = openProjectDetailId != null || currentDest != TopDestination.DASHBOARD) {
        when {
            openProjectDetailId != null -> openProjectDetailId = null
            else -> currentDest = TopDestination.DASHBOARD
        }
    }

    val activeProject = remember(projects, selectedProjectId) {
        selectedProjectId?.let { id -> projects.find { it.id == id } }
    }
    val detailProject = remember(projects, openProjectDetailId) {
        openProjectDetailId?.let { id -> projects.find { it.id == id } }
    }

    val bgColor = MaterialTheme.colorScheme.background
    val atmosphericBackdrop = Modifier
        .fillMaxSize()
        .background(bgColor)
        .drawBehind {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(tokens.purpleGlow, bgColor.copy(alpha = 0f)),
                    center = Offset(size.width * 0.15f, size.height * 0.12f),
                    radius = size.maxDimension * 0.65f
                )
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(tokens.blueGlow, bgColor.copy(alpha = 0f)),
                    center = Offset(size.width * 0.90f, size.height * 0.38f),
                    radius = size.maxDimension * 0.60f
                )
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(tokens.amberGlow, bgColor.copy(alpha = 0f)),
                    center = Offset(size.width * 0.25f, size.height * 0.92f),
                    radius = size.maxDimension * 0.45f
                )
            )
        }

    BoxWithConstraints(modifier = atmosphericBackdrop) {
        val useRail = maxWidth >= 700.dp

        Scaffold(
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useRail && detailProject == null) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.94f),
                        windowInsets = WindowInsets.navigationBars,
                        tonalElevation = 0.dp
                    ) {
                        TopDestination.entries.forEach { dest ->
                            val selected = currentDest == dest
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    openProjectDetailId = null
                                    currentDest = dest
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label,
                                        modifier = Modifier.size(22.dp)
                                    )
                                },
                                label = { Text(dest.label, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.90f),
                        modifier = Modifier.fillMaxHeight().statusBarsPadding()
                    ) {
                        Spacer(Modifier.height(16.dp))
                        TopDestination.entries.forEach { dest ->
                            val selected = currentDest == dest && detailProject == null
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    openProjectDetailId = null
                                    currentDest = dest
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label, maxLines = 1) },
                                modifier = Modifier.testTag("rail_${dest.testTag}")
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    val contentWidthModifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 920.dp)

                    if (detailProject != null) {
                        ProjectDetailScreen(
                            project = detailProject,
                            characters = characters,
                            defaultVideoRatio = settings.defaultVideoRatio,
                            audioPlanState = audioPlanState,
                            voiceReader = voiceReader,
                            onBack = { openProjectDetailId = null },
                            onUpdateProject = { viewModel.updateProject(it) },
                            onUpdateProjectWithToast = { proj, toast -> viewModel.updateProject(proj, toast) },
                            onGenerateAudioPlan = { proj, mood -> viewModel.generateAudioPlanForProject(proj, mood) },
                            onDuplicateProject = { viewModel.duplicateProject(it) },
                            onDeleteProject = { viewModel.deleteProject(it) },
                            onLaunchToolForProject = { tab, projectId ->
                                viewModel.selectActiveProject(projectId)
                                activeStudioTab = tab
                                openProjectDetailId = null
                                currentDest = TopDestination.AI_TOOLS
                            },
                            onExportTxt = { name, body -> viewModel.requestTxtExport(name, body) },
                            onShowMessage = { viewModel.showMessage(it) },
                            modifier = contentWidthModifier
                        )
                    } else {
                        Crossfade(targetState = currentDest, label = "TopDestination") { dest ->
                            when (dest) {
                                TopDestination.DASHBOARD -> DashboardScreen(
                                    projects = projects,
                                    characters = characters,
                                    onCreateNewProject = {
                                        showCreateProjectOnOpen = true
                                        projectFilter = CategoryGroup.ALL
                                        currentDest = TopDestination.PROJECTS
                                    },
                                    onOpenTool = { tab, category ->
                                        activeStudioTab = tab
                                        initialStoryCategory = category
                                        currentDest = TopDestination.AI_TOOLS
                                    },
                                    onOpenProjectsFiltered = { group ->
                                        projectFilter = group
                                        currentDest = TopDestination.PROJECTS
                                    },
                                    onOpenCharacters = { currentDest = TopDestination.CAST },
                                    onOpenSettings = { currentDest = TopDestination.SETTINGS },
                                    onOpenProjectDetail = { id ->
                                        viewModel.selectActiveProject(id)
                                        openProjectDetailId = id
                                    },
                                    modifier = contentWidthModifier
                                )

                                TopDestination.PROJECTS -> ProjectsScreen(
                                    projects = projects,
                                    characters = characters,
                                    initialFilter = projectFilter,
                                    onOpenDetail = { id ->
                                        viewModel.selectActiveProject(id)
                                        openProjectDetailId = id
                                    },
                                    onCreateProject = { title, category, lang, duration, charCount, atmosphere, hook, ending, narration ->
                                        viewModel.createProject(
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
                                    },
                                    onUpdateProject = { viewModel.updateProject(it) },
                                    onDuplicateProject = { viewModel.duplicateProject(it) },
                                    onDeleteProject = { viewModel.deleteProject(it) },
                                    onExportProject = { proj ->
                                        viewModel.requestTxtExport(proj.title, proj.toExportText(characters))
                                    },
                                    showCreateDialogInitially = showCreateProjectOnOpen,
                                    onDismissInitialCreate = { showCreateProjectOnOpen = false },
                                    modifier = contentWidthModifier
                                )

                                TopDestination.AI_TOOLS -> AiStudioHubScreen(
                                    activeTab = activeStudioTab,
                                    onSelectTab = { activeStudioTab = it },
                                    settings = settings,
                                    projects = projects,
                                    characters = characters,
                                    activeProject = activeProject,
                                    initialStoryCategory = initialStoryCategory,
                                    pipelineRunning = pipelineRunning,
                                    pipelineStages = pipelineStages,
                                    pipelineCreatedProjectId = pipelineCreatedProjectId,
                                    storyState = storyState,
                                    sceneState = sceneState,
                                    dialogueState = dialogueState,
                                    videoPromptState = videoPromptState,
                                    voiceReader = voiceReader,
                                    onStartPipeline = { viewModel.runCompleteFilmPipeline(it) },
                                    onOpenCreatedProject = { pid ->
                                        viewModel.selectActiveProject(pid)
                                        openProjectDetailId = pid
                                    },
                                    onGenerateStory = { viewModel.generateStory(it) },
                                    onUpdateEditableStory = { viewModel.updateEditableStory(it) },
                                    onSaveStoryToProject = { title, cat, lang, dur, chars, atmo, hook, end, narr, text, castIds, pid ->
                                        viewModel.saveStoryToProject(title, cat, lang, dur, chars, atmo, hook, end, narr, text, castIds, pid)
                                    },
                                    onGenerateScenes = { viewModel.generateScenes(it) },
                                    onUpdateScene = { viewModel.updateSceneItem(it) },
                                    onSaveScenesToProject = { pid, list -> viewModel.saveScenesToProject(pid, list) },
                                    onGenerateDialogues = { viewModel.generateDialogues(it) },
                                    onUpdateDialogue = { viewModel.updateDialogueLine(it) },
                                    onSaveDialoguesToProject = { pid, list -> viewModel.saveDialoguesToProject(pid, list) },
                                    onGenerateVideoPrompts = { viewModel.generateVideoPrompts(it) },
                                    onUpdateVideoPrompt = { viewModel.updateVideoPromptItem(it) },
                                    onSaveVideoPromptsToProject = { pid, list -> viewModel.saveVideoPromptsToProject(pid, list) },
                                    onExportTxt = { name, body -> viewModel.requestTxtExport(name, body) },
                                    onShowMessage = { viewModel.showMessage(it) },
                                    modifier = contentWidthModifier
                                )

                                TopDestination.CAST -> CharactersScreen(
                                    characters = characters,
                                    enhanceState = characterEnhanceState,
                                    onSaveCharacter = { viewModel.saveCharacter(it) },
                                    onDeleteCharacter = { viewModel.deleteCharacter(it) },
                                    onEnhanceCharacter = { draft, hint -> viewModel.enhanceCharacter(draft, hint) },
                                    onClearEnhanceState = { viewModel.clearCharacterEnhanceState() },
                                    onShowMessage = { viewModel.showMessage(it) },
                                    modifier = contentWidthModifier
                                )

                                TopDestination.SETTINGS -> SettingsScreen(
                                    settings = settings,
                                    projectCount = projects.size,
                                    characterCount = characters.size,
                                    onUpdateTheme = { viewModel.updateTheme(it) },
                                    onUpdateLanguage = { viewModel.updateDefaultLanguage(it) },
                                    onUpdateVideoRatio = { viewModel.updateDefaultVideoRatio(it) },
                                    onUpdateSceneDuration = { viewModel.updateDefaultSceneDuration(it) },
                                    onUpdatePromptStyle = { viewModel.updateDefaultPromptStyle(it) },
                                    onClearAllData = { viewModel.clearAllData() },
                                    modifier = contentWidthModifier
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

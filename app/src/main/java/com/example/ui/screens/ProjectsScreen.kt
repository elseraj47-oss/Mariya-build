package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.MovieCreation
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.CategoryGroup
import com.example.data.model.CharacterProfile
import com.example.data.model.FilmProject
import com.example.data.model.StoryCategory
import com.example.data.model.StoryLanguage
import com.example.ui.components.CategoryBadge
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.StudioDropdownField
import com.example.ui.components.StudioEmptyState
import com.example.ui.components.StudioSectionHeader
import com.example.ui.components.studioTextFieldColors
import com.example.ui.theme.CinemaAmber
import com.example.ui.theme.CinemaPurple
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.StatusSuccess
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ProjectsScreen(
    projects: List<FilmProject>,
    characters: List<CharacterProfile>,
    initialFilter: CategoryGroup,
    onOpenDetail: (String) -> Unit,
    onCreateProject: (
        title: String,
        category: StoryCategory,
        language: StoryLanguage,
        durationMinutes: Int,
        characterCount: Int,
        atmosphere: String,
        openingHook: String,
        endingStyle: String,
        narrationStyle: String
    ) -> Unit,
    onUpdateProject: (FilmProject) -> Unit,
    onDuplicateProject: (FilmProject) -> Unit,
    onDeleteProject: (String) -> Unit,
    onExportProject: (FilmProject) -> Unit,
    showCreateDialogInitially: Boolean,
    onDismissInitialCreate: () -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedGroup by remember(initialFilter) { mutableStateOf(initialFilter) }
    var showCreateDialog by remember(showCreateDialogInitially) { mutableStateOf(showCreateDialogInitially) }
    var editingProject by remember { mutableStateOf<FilmProject?>(null) }
    var deletingProject by remember { mutableStateOf<FilmProject?>(null) }

    val filteredProjects = remember(projects, searchQuery, selectedGroup) {
        projects.filter { project ->
            val matchesGroup = selectedGroup == CategoryGroup.ALL || project.category.group == selectedGroup
            val q = searchQuery.trim()
            val matchesQuery = q.isEmpty() ||
                project.title.contains(q, ignoreCase = true) ||
                project.category.displayName.contains(q, ignoreCase = true) ||
                project.atmosphere.contains(q, ignoreCase = true) ||
                project.storyContent.contains(q, ignoreCase = true)
            matchesGroup && matchesQuery
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Projects",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "${projects.size} saved locally on device",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    GradientPrimaryButton(
                        text = "New",
                        onClick = { showCreateDialog = true },
                        icon = Icons.Outlined.Add,
                        testTag = "projects_new_button"
                    )
                }
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search title, genre, or script...") },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = "Search") },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Outlined.Close, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = studioTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("projects_search_input")
                )
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CategoryGroup.entries.forEach { group ->
                        val count = if (group == CategoryGroup.ALL) projects.size else projects.count { it.category.group == group }
                        FilterChip(
                            selected = selectedGroup == group,
                            onClick = { selectedGroup = group },
                            label = { Text("${group.label} ($count)") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            modifier = Modifier.testTag("filter_${group.name.lowercase()}")
                        )
                    }
                }
            }

            if (filteredProjects.isEmpty()) {
                item {
                    StudioEmptyState(
                        icon = Icons.Outlined.FolderOpen,
                        title = if (projects.isEmpty()) "No projects yet" else "No matching projects",
                        subtitle = if (projects.isEmpty()) {
                            "Start a new film project to organize your story, cast, scenes, Hindi dialogues, and AI video prompts."
                        } else {
                            "Try clearing your search or switching category filter."
                        },
                        actionLabel = if (projects.isEmpty()) "Create First Project" else null,
                        onAction = if (projects.isEmpty()) ({ showCreateDialog = true }) else null
                    )
                }
            } else {
                items(filteredProjects, key = { it.id }) { project ->
                    ProjectManagementCard(
                        project = project,
                        onOpen = { onOpenDetail(project.id) },
                        onEdit = { editingProject = project },
                        onDuplicate = { onDuplicateProject(project) },
                        onExport = { onExportProject(project) },
                        onDelete = { deletingProject = project }
                    )
                }
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }

    if (showCreateDialog) {
        ProjectFormDialog(
            titleHeading = "Create Film Project",
            initialProject = null,
            onDismiss = {
                showCreateDialog = false
                onDismissInitialCreate()
            },
            onSave = { title, category, lang, duration, charCount, atmosphere, hook, ending, narration ->
                onCreateProject(title, category, lang, duration, charCount, atmosphere, hook, ending, narration)
                showCreateDialog = false
                onDismissInitialCreate()
            }
        )
    }

    editingProject?.let { existing ->
        ProjectFormDialog(
            titleHeading = "Edit Project Details",
            initialProject = existing,
            onDismiss = { editingProject = null },
            onSave = { title, category, lang, duration, charCount, atmosphere, hook, ending, narration ->
                onUpdateProject(
                    existing.copy(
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
                editingProject = null
            }
        )
    }

    deletingProject?.let { target ->
        AlertDialog(
            onDismissRequest = { deletingProject = null },
            title = { Text("Delete Project?") },
            text = { Text("\"${target.title}\" and all its scenes, dialogues, and prompts will be permanently removed from this device.") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteProject(target.id)
                        deletingProject = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { deletingProject = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun ProjectManagementCard(
    project: FilmProject,
    onOpen: () -> Unit,
    onEdit: () -> Unit,
    onDuplicate: () -> Unit,
    onExport: () -> Unit,
    onDelete: () -> Unit
) {
    val dateFormat = remember { SimpleDateFormat("MMM d, yyyy", Locale.getDefault()) }
    val thumbnailFile = remember(project.scenes) {
        project.scenes
            .map { it.storyboardImagePath }
            .firstOrNull { it.isNotBlank() && File(it).exists() }
            ?.let(::File)
    }
    val (statusLabel, statusColor) = remember(project) {
        when {
            project.storyContent.isNotBlank() && project.scenes.isNotEmpty() &&
                project.dialogues.isNotEmpty() && project.videoPrompts.isNotEmpty() -> "READY" to StatusSuccess
            project.scenes.isNotEmpty() -> "SCENES" to ElectricBlue
            project.storyContent.isNotBlank() -> "SCRIPT" to CinemaPurple
            else -> "DRAFT" to CinemaAmber
        }
    }
    GlassCard(
        modifier = Modifier.fillMaxWidth().testTag("project_card_${project.id}"),
        onClick = onOpen,
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CategoryBadge(project.category)
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = statusColor.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = statusLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = statusColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
            Text(
                text = dateFormat.format(Date(project.updatedAt)),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (thumbnailFile != null) {
                AsyncImage(
                    model = thumbnailFile,
                    contentDescription = "Thumbnail for ${project.title}",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(60.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(statusColor.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.MovieCreation,
                        contentDescription = null,
                        tint = statusColor,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = project.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (project.storyContent.isNotBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = project.storyContent.lineSequence().firstOrNull { it.isNotBlank() }.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = "${project.language.displayName} • ${project.durationMinutes}m • ${project.scenes.size} scenes • ${project.dialogues.size} dialogues • ${project.videoPrompts.size} prompts",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.secondary
        )
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onEdit, modifier = Modifier.testTag("project_edit_btn")) {
                Icon(Icons.Outlined.Edit, contentDescription = "Edit project", modifier = Modifier.size(20.dp))
            }
            IconButton(onClick = onDuplicate, modifier = Modifier.testTag("project_duplicate_btn")) {
                Icon(Icons.Outlined.ContentCopy, contentDescription = "Duplicate project", modifier = Modifier.size(20.dp))
            }
            IconButton(onClick = onExport, modifier = Modifier.testTag("project_export_btn")) {
                Icon(Icons.Outlined.Description, contentDescription = "Export TXT", modifier = Modifier.size(20.dp))
            }
            IconButton(onClick = onDelete, modifier = Modifier.testTag("project_delete_btn")) {
                Icon(
                    Icons.Outlined.DeleteOutline,
                    contentDescription = "Delete project",
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun ProjectFormDialog(
    titleHeading: String,
    initialProject: FilmProject?,
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        category: StoryCategory,
        language: StoryLanguage,
        durationMinutes: Int,
        characterCount: Int,
        atmosphere: String,
        openingHook: String,
        endingStyle: String,
        narrationStyle: String
    ) -> Unit
) {
    var title by remember { mutableStateOf(initialProject?.title ?: "") }
    var category by remember { mutableStateOf(initialProject?.category ?: StoryCategory.SUPERNATURAL_HORROR) }
    var language by remember { mutableStateOf(initialProject?.language ?: StoryLanguage.HINDI) }
    var duration by remember { mutableStateOf((initialProject?.durationMinutes ?: 5).toString()) }
    var charCount by remember { mutableStateOf((initialProject?.characterCount ?: 3).toString()) }
    var atmosphere by remember { mutableStateOf(initialProject?.atmosphere ?: category.defaultAtmosphere) }
    var hook by remember { mutableStateOf(initialProject?.openingHook ?: "Chilling Cold Open") }
    var ending by remember { mutableStateOf(initialProject?.endingStyle ?: "Twisted Cliffhanger") }
    var narration by remember { mutableStateOf(initialProject?.narrationStyle ?: "Deep Cinematic Narrator") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(titleHeading) },
        text = {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                item {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Project Title") },
                        placeholder = { Text("e.g., Kali Haveli") },
                        singleLine = true,
                        colors = studioTextFieldColors(),
                        modifier = Modifier.fillMaxWidth().testTag("project_form_title")
                    )
                }
                item {
                    StudioDropdownField(
                        label = "Story Category",
                        selectedText = category.displayName,
                        items = StoryCategory.entries,
                        itemLabel = { it.displayName },
                        onItemSelected = {
                            category = it
                            if (initialProject == null) atmosphere = it.defaultAtmosphere
                        }
                    )
                }
                item {
                    StudioDropdownField(
                        label = "Language",
                        selectedText = language.displayName,
                        items = StoryLanguage.entries,
                        itemLabel = { it.displayName },
                        onItemSelected = { language = it }
                    )
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = duration,
                            onValueChange = { duration = it.filter(Char::isDigit) },
                            label = { Text("Minutes") },
                            singleLine = true,
                            colors = studioTextFieldColors(),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = charCount,
                            onValueChange = { charCount = it.filter(Char::isDigit) },
                            label = { Text("Cast #") },
                            singleLine = true,
                            colors = studioTextFieldColors(),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                item {
                    OutlinedTextField(
                        value = atmosphere,
                        onValueChange = { atmosphere = it },
                        label = { Text("Atmosphere") },
                        colors = studioTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = hook,
                        onValueChange = { hook = it },
                        label = { Text("Opening Hook") },
                        colors = studioTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = ending,
                        onValueChange = { ending = it },
                        label = { Text("Ending Style") },
                        colors = studioTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = narration,
                        onValueChange = { narration = it },
                        label = { Text("Narration Style") },
                        colors = studioTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        title.trim().ifBlank { "Untitled ${category.displayName}" },
                        category,
                        language,
                        duration.toIntOrNull()?.coerceIn(1, 180) ?: 5,
                        charCount.toIntOrNull()?.coerceIn(1, 20) ?: 3,
                        atmosphere.trim().ifBlank { category.defaultAtmosphere },
                        hook.trim().ifBlank { "Cold Open" },
                        ending.trim().ifBlank { "Cliffhanger" },
                        narration.trim().ifBlank { "Cinematic Narrator" }
                    )
                },
                modifier = Modifier.testTag("project_form_save")
            ) {
                Text("Save Project")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

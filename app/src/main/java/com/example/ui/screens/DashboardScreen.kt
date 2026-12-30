package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.MovieCreation
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.VideoCameraBack
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.CategoryGroup
import com.example.data.model.CharacterProfile
import com.example.data.model.FilmProject
import com.example.data.model.StoryCategory
import com.example.ui.components.CategoryBadge
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.StudioEmptyState
import com.example.ui.components.StudioSectionHeader
import com.example.ui.theme.CinemaAmber
import com.example.ui.theme.CinemaOrange
import com.example.ui.theme.CinemaPurple
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.LocalStudioTokens
import com.example.ui.theme.StatusHorrorAccent
import com.example.ui.theme.StatusSuccess
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class StudioToolTab(val label: String) {
    COMPLETE_FILM("1-Min Film"),
    STORY("Story"),
    SCENES("Scenes"),
    DIALOGUE("Dialogue"),
    VIDEO_PROMPTS("Seedance")
}

private data class QuickToolItem(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: Color,
    val testTag: String,
    val onClick: () -> Unit
)

@Composable
fun DashboardScreen(
    projects: List<FilmProject>,
    characters: List<CharacterProfile>,
    onCreateNewProject: () -> Unit,
    onOpenTool: (StudioToolTab, StoryCategory?) -> Unit,
    onOpenProjectsFiltered: (CategoryGroup) -> Unit,
    onOpenCharacters: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenProjectDetail: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val horrorCount = remember(projects) { projects.count { it.category.isHorror } }
    val mythologyCount = remember(projects) { projects.count { it.category.isMythology } }
    val recentProjects = remember(projects) { projects.take(4) }

    val quickTools = remember(onOpenTool, onOpenCharacters, onOpenSettings, characters.size) {
        listOf(
            QuickToolItem(
                title = "1-Min Film Planner",
                subtitle = "Exact 60s • 6 scenes",
                icon = Icons.Outlined.AutoAwesome,
                accent = ElectricBlue,
                testTag = "quick_complete_film_tool",
                onClick = { onOpenTool(StudioToolTab.COMPLETE_FILM, null) }
            ),
            QuickToolItem(
                title = "Story Writer",
                subtitle = "Horror & Mythology",
                icon = Icons.Outlined.AutoStories,
                accent = CinemaPurple,
                testTag = "quick_story_tool",
                onClick = { onOpenTool(StudioToolTab.STORY, null) }
            ),
            QuickToolItem(
                title = "Scene Storyboard",
                subtitle = "Image + Video prompts",
                icon = Icons.Outlined.MovieCreation,
                accent = Color(0xFF38BDF8),
                testTag = "quick_scene_tool",
                onClick = { onOpenTool(StudioToolTab.SCENES, null) }
            ),
            QuickToolItem(
                title = "Hindi Dialogue",
                subtitle = "Devanagari & TTS preview",
                icon = Icons.Outlined.RecordVoiceOver,
                accent = CinemaOrange,
                testTag = "quick_dialogue_tool",
                onClick = { onOpenTool(StudioToolTab.DIALOGUE, null) }
            ),
            QuickToolItem(
                title = "Seedance 2.5 Prompts",
                subtitle = "Camera, motion & SFX",
                icon = Icons.Outlined.Videocam,
                accent = Color(0xFF818CF8),
                testTag = "quick_video_tool",
                onClick = { onOpenTool(StudioToolTab.VIDEO_PROMPTS, null) }
            ),
            QuickToolItem(
                title = "Cast Library",
                subtitle = "${characters.size} consistent profiles",
                icon = Icons.Outlined.Group,
                accent = Color(0xFF34D399),
                testTag = "quick_cast_tool",
                onClick = onOpenCharacters
            ),
            QuickToolItem(
                title = "Studio Settings",
                subtitle = "Theme & local defaults",
                icon = Icons.Outlined.Settings,
                accent = CinemaAmber,
                testTag = "quick_settings_tool",
                onClick = onOpenSettings
            )
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Hero Welcome Banner
        item {
            HeroStudioBanner(
                onCreateNewProject = onCreateNewProject,
                onOpenCompleteFilm = { onOpenTool(StudioToolTab.COMPLETE_FILM, null) }
            )
        }

        // Studio Stats Row
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricStatCard(
                        label = "Total Projects",
                        value = projects.size.toString(),
                        accent = CinemaPurple,
                        icon = Icons.Outlined.FolderOpen,
                        onClick = { onOpenProjectsFiltered(CategoryGroup.ALL) },
                        modifier = Modifier.weight(1f).testTag("stat_total_projects")
                    )
                    MetricStatCard(
                        label = "Horror Stories",
                        value = horrorCount.toString(),
                        accent = StatusHorrorAccent,
                        icon = Icons.Outlined.VideoCameraBack,
                        onClick = { onOpenProjectsFiltered(CategoryGroup.HORROR) },
                        modifier = Modifier.weight(1f).testTag("stat_horror_stories")
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricStatCard(
                        label = "Mythological",
                        value = mythologyCount.toString(),
                        accent = CinemaOrange,
                        icon = Icons.Outlined.AutoAwesome,
                        onClick = { onOpenProjectsFiltered(CategoryGroup.MYTHOLOGY) },
                        modifier = Modifier.weight(1f).testTag("stat_mythology_stories")
                    )
                    MetricStatCard(
                        label = "Saved Cast",
                        value = characters.size.toString(),
                        accent = ElectricBlue,
                        icon = Icons.Outlined.Group,
                        onClick = onOpenCharacters,
                        modifier = Modifier.weight(1f).testTag("stat_saved_cast")
                    )
                }
            }
        }

        // Genre Spotlight Cards
        item {
            StudioSectionHeader(
                title = "Signature Genres",
                subtitle = "Jump straight into our flagship storytelling engines"
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GenreArtworkCard(
                    title = "Horror Studio",
                    subtitle = "Extreme • Psychological • Supernatural",
                    imageRes = R.drawable.img_cat_horror_1798595863797,
                    accent = StatusHorrorAccent,
                    onClick = { onOpenTool(StudioToolTab.STORY, StoryCategory.SUPERNATURAL_HORROR) },
                    modifier = Modifier.weight(1f).testTag("spotlight_horror")
                )
                GenreArtworkCard(
                    title = "Mythology Epic",
                    subtitle = "Mahabharata • Ramayana • Mahadev",
                    imageRes = R.drawable.img_cat_mythology_1798595864621,
                    accent = CinemaAmber,
                    onClick = { onOpenTool(StudioToolTab.STORY, StoryCategory.MAHADEV) },
                    modifier = Modifier.weight(1f).testTag("spotlight_mythology")
                )
            }
        }

        // Quick Access Tools Grid
        item {
            StudioSectionHeader(
                title = "Quick Access Tools",
                subtitle = "End-to-end AI filmmaking workflow"
            )
            Spacer(Modifier.height(10.dp))
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val columns = if (maxWidth >= 560.dp) 3 else 2
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    quickTools.chunked(columns).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowItems.forEach { item ->
                                QuickToolCard(
                                    item = item,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(columns - rowItems.size) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        // Recent Projects Section
        item {
            StudioSectionHeader(
                title = "Recent Projects",
                subtitle = "Locally persisted on this device",
                actionLabel = if (projects.isNotEmpty()) "View All" else null,
                onActionClick = { onOpenProjectsFiltered(CategoryGroup.ALL) }
            )
        }

        if (recentProjects.isEmpty()) {
            item {
                StudioEmptyState(
                    icon = Icons.Outlined.MovieCreation,
                    title = "Your Soundstage Is Ready",
                    subtitle = "Create your first project or launch the AI Story Generator to craft scripts, scenes, Hindi dialogues, and video prompts.",
                    actionLabel = "Create New Project",
                    onAction = onCreateNewProject
                )
            }
        } else {
            items(recentProjects, key = { it.id }) { project ->
                RecentProjectRowCard(
                    project = project,
                    onClick = { onOpenProjectDetail(project.id) }
                )
            }
        }

        item { Spacer(Modifier.height(24.dp)) }
    }
}

@Composable
private fun HeroStudioBanner(
    onCreateNewProject: () -> Unit,
    onOpenCompleteFilm: () -> Unit
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_studio_hero_1798595863892)
    } else null

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Color(0xFF0A0A12))
    ) {
        AsyncImage(
            model = R.drawable.img_studio_hero_1798595863892,
            contentDescription = "Mariya AI Film Studio hero banner",
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(232.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(232.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0x9907070B),
                            Color(0xAA0A0A14),
                            Color(0xF507070B)
                        )
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(232.dp)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            CinemaPurple.copy(alpha = 0.24f),
                            Color.Transparent,
                            ElectricBlue.copy(alpha = 0.20f)
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(99.dp),
                color = Color(0xCC11111A),
                border = BorderStroke(1.dp, StatusSuccess.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(StatusSuccess)
                    )
                    Text(
                        text = "100% FREE • NO BILLING",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }
            }
            Text(
                text = "MARIYA AI\nFILM STUDIO",
                style = MaterialTheme.typography.displayMedium,
                color = Color.White
            )
            Text(
                text = "Free Offline Pre-Production & Seedance 2.5 Prompt Studio.",
                style = MaterialTheme.typography.labelMedium,
                color = Color(0xFFD6DCE8),
                maxLines = 2
            )
            Spacer(Modifier.height(2.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GradientPrimaryButton(
                    text = "1-Min Film",
                    onClick = onOpenCompleteFilm,
                    icon = Icons.Outlined.AutoAwesome,
                    testTag = "hero_complete_film_button"
                )
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xAA171726),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.20f)),
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = onCreateNewProject)
                        .testTag("hero_new_project_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = null,
                            tint = ElectricBlue,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "New Project",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricStatCard(
    label: String,
    value: String,
    accent: Color,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier,
        borderColor = accent.copy(alpha = 0.26f),
        onClick = onClick,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun GenreArtworkCard(
    title: String,
    subtitle: String,
    imageRes: Int,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val previewPainter = if (LocalInspectionMode.current) painterResource(imageRes) else null
    Box(
        modifier = modifier
            .aspectRatio(4f / 3f)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
    ) {
        AsyncImage(
            model = imageRes,
            contentDescription = title,
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color(0xBB07070B),
                            Color(0xF007070B)
                        )
                    )
                )
        )
        Surface(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp),
            shape = RoundedCornerShape(99.dp),
            color = accent.copy(alpha = 0.25f),
            border = BorderStroke(1.dp, accent.copy(alpha = 0.6f))
        ) {
            Text(
                text = "START",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
            )
        }
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFD5DBE7),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun QuickToolCard(
    item: QuickToolItem,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier.testTag(item.testTag),
        borderColor = item.accent.copy(alpha = 0.22f),
        onClick = item.onClick,
        contentPadding = PaddingValues(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(item.accent.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = item.icon,
                contentDescription = null,
                tint = item.accent,
                modifier = Modifier.size(21.dp)
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = item.title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = item.subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun RecentProjectRowCard(
    project: FilmProject,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalStudioTokens.current
    val dateFormat = remember { SimpleDateFormat("MMM d", Locale.getDefault()) }
    GlassCard(
        modifier = modifier.fillMaxWidth(),
        onClick = onClick,
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CategoryBadge(project.category)
                    Text(
                        text = dateFormat.format(Date(project.updatedAt)),
                        style = MaterialTheme.typography.labelSmall,
                        color = tokens.subtleText
                    )
                }
                Text(
                    text = project.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${project.language.displayName} • ${project.durationMinutes} min • ${project.scenes.size} scenes • ${project.dialogues.size} lines",
                    style = MaterialTheme.typography.bodySmall,
                    color = tokens.subtleText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                contentDescription = "Open project",
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

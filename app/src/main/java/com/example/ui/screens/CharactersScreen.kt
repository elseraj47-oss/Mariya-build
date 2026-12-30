package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.CharacterProfile
import com.example.ui.AiTaskState
import com.example.ui.components.AiErrorBanner
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.StudioEmptyState
import com.example.ui.components.copyToClipboard
import com.example.ui.components.studioTextFieldColors
import com.example.ui.theme.CinemaAmber
import com.example.ui.theme.MonoFontFamily
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

@Composable
fun CharactersScreen(
    characters: List<CharacterProfile>,
    enhanceState: AiTaskState<CharacterProfile>,
    onSaveCharacter: (CharacterProfile) -> Unit,
    onDeleteCharacter: (String) -> Unit,
    onEnhanceCharacter: (CharacterProfile, String) -> Unit,
    onClearEnhanceState: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var editingCharacter by remember { mutableStateOf<CharacterProfile?>(null) }
    var showFormDialog by remember { mutableStateOf(false) }
    var deletingCharacter by remember { mutableStateOf<CharacterProfile?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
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
                        text = "Cast Library",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Character consistency locked across every scene",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                GradientPrimaryButton(
                    text = "New",
                    onClick = {
                        editingCharacter = null
                        onClearEnhanceState()
                        showFormDialog = true
                    },
                    icon = Icons.Outlined.Add,
                    testTag = "characters_new_button"
                )
            }
        }

        if (characters.isEmpty()) {
            item {
                StudioEmptyState(
                    icon = Icons.Outlined.Group,
                    title = "No saved characters yet",
                    subtitle = "Create reusable character profiles with locked face, hairstyle, outfit, build, and voice details to reuse across horror & mythology projects.",
                    actionLabel = "Create Character",
                    onAction = {
                        editingCharacter = null
                        onClearEnhanceState()
                        showFormDialog = true
                    }
                )
            }
        } else {
            items(characters, key = { it.id }) { character ->
                CharacterProfileCard(
                    character = character,
                    onToggleFavorite = { onSaveCharacter(character.copy(isFavorite = !character.isFavorite)) },
                    onCopyPrompt = {
                        copyToClipboard(context, character.name, character.toConsistencyBlock())
                        onShowMessage("Consistency profile copied")
                    },
                    onEdit = {
                        editingCharacter = character
                        onClearEnhanceState()
                        showFormDialog = true
                    },
                    onDelete = { deletingCharacter = character }
                )
            }
        }

        item { Spacer(Modifier.height(24.dp)) }
    }

    if (showFormDialog) {
        CharacterFormDialog(
            initialCharacter = editingCharacter,
            enhanceState = enhanceState,
            onEnhance = onEnhanceCharacter,
            onDismiss = {
                showFormDialog = false
                onClearEnhanceState()
            },
            onSave = { saved ->
                onSaveCharacter(saved)
                showFormDialog = false
                onClearEnhanceState()
            }
        )
    }

    deletingCharacter?.let { target ->
        AlertDialog(
            onDismissRequest = { deletingCharacter = null },
            title = { Text("Delete Character?") },
            text = { Text("Remove \"${target.name}\" from your saved Cast Library?") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteCharacter(target.id)
                        deletingCharacter = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { deletingCharacter = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun CharacterProfileCard(
    character: CharacterProfile,
    onToggleFavorite: () -> Unit,
    onCopyPrompt: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val refFile = remember(character.referenceImagePath) {
        character.referenceImagePath.takeIf { it.isNotBlank() }?.let(::File)?.takeIf { it.exists() }
    }
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (refFile != null) {
                AsyncImage(
                    model = refFile,
                    contentDescription = "Reference photo for ${character.name}",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(14.dp))
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Person,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = character.name,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${character.ageCategory} • ${character.gender}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            IconButton(onClick = onToggleFavorite) {
                Icon(
                    imageVector = if (character.isFavorite) Icons.Outlined.Star else Icons.Outlined.StarBorder,
                    contentDescription = "Favorite character",
                    tint = if (character.isFavorite) CinemaAmber else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        CharacterAttrLine("Face", character.faceDescription)
        CharacterAttrLine("Hair", character.hairstyle)
        CharacterAttrLine("Outfit", character.clothing)
        CharacterAttrLine("Build", character.bodyAppearance)
        CharacterAttrLine("Personality", character.personality)
        CharacterAttrLine("Voice", character.voiceDescription)
        CharacterAttrLine("Traits", character.specialCharacteristics)

        Spacer(Modifier.height(8.dp))
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest
        ) {
            Text(
                text = character.toConsistencyBlock(),
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(10.dp)
            )
        }
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            IconButton(onClick = onCopyPrompt) {
                Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy consistency lock", Modifier.size(20.dp))
            }
            IconButton(onClick = onEdit) {
                Icon(Icons.Outlined.Edit, contentDescription = "Edit character", Modifier.size(20.dp))
            }
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Outlined.DeleteOutline,
                    contentDescription = "Delete character",
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun CharacterAttrLine(label: String, value: String) {
    if (value.isBlank()) return
    Row(modifier = Modifier.padding(vertical = 2.dp)) {
        Text(
            text = "$label: ",
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun CharacterFormDialog(
    initialCharacter: CharacterProfile?,
    enhanceState: AiTaskState<CharacterProfile>,
    onEnhance: (CharacterProfile, String) -> Unit,
    onDismiss: () -> Unit,
    onSave: (CharacterProfile) -> Unit
) {
    val context = LocalContext.current
    val draftId = remember(initialCharacter?.id) { initialCharacter?.id ?: UUID.randomUUID().toString() }
    var name by remember { mutableStateOf(initialCharacter?.name ?: "") }
    var ageCategory by remember { mutableStateOf(initialCharacter?.ageCategory ?: "Late 20s") }
    var gender by remember { mutableStateOf(initialCharacter?.gender ?: "Male") }
    var face by remember { mutableStateOf(initialCharacter?.faceDescription ?: "") }
    var hair by remember { mutableStateOf(initialCharacter?.hairstyle ?: "") }
    var clothing by remember { mutableStateOf(initialCharacter?.clothing ?: "") }
    var body by remember { mutableStateOf(initialCharacter?.bodyAppearance ?: "") }
    var personality by remember { mutableStateOf(initialCharacter?.personality ?: "") }
    var voice by remember { mutableStateOf(initialCharacter?.voiceDescription ?: "") }
    var traits by remember { mutableStateOf(initialCharacter?.specialCharacteristics ?: "") }
    var referenceImagePath by remember { mutableStateOf(initialCharacter?.referenceImagePath ?: "") }
    var genreHint by remember { mutableStateOf("Supernatural Horror / Indian Mythology") }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                val dir = File(context.filesDir, "characters").apply { mkdirs() }
                val dest = File(dir, "$draftId.jpg")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(dest).use { output -> input.copyTo(output) }
                }
                referenceImagePath = dest.absolutePath
            }
        }
    }

    LaunchedEffect(enhanceState) {
        if (enhanceState is AiTaskState.Success) {
            val e = enhanceState.data
            face = e.faceDescription
            hair = e.hairstyle
            clothing = e.clothing
            body = e.bodyAppearance
            personality = e.personality
            voice = e.voiceDescription
            traits = e.specialCharacteristics
        }
    }

    val previewFile = remember(referenceImagePath) {
        referenceImagePath.takeIf { it.isNotBlank() }?.let(::File)?.takeIf { it.exists() }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialCharacter == null) "Create Character" else "Edit Character") },
        text = {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (previewFile != null) {
                            AsyncImage(
                                model = previewFile,
                                contentDescription = "Selected character reference photo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(14.dp))
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Outlined.Person, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        OutlinedButton(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).testTag("character_pick_photo_button")
                        ) {
                            Icon(Icons.Outlined.AddPhotoAlternate, null, Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (previewFile != null) "Change Photo" else "Reference Photo")
                        }
                    }
                }
                item {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Character Name *") },
                        placeholder = { Text("e.g., Arjun Rathore") },
                        singleLine = true,
                        colors = studioTextFieldColors(),
                        modifier = Modifier.fillMaxWidth().testTag("character_name_input")
                    )
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = ageCategory,
                            onValueChange = { ageCategory = it },
                            label = { Text("Age Category") },
                            singleLine = true,
                            colors = studioTextFieldColors(),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = gender,
                            onValueChange = { gender = it },
                            label = { Text("Gender") },
                            singleLine = true,
                            colors = studioTextFieldColors(),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                item {
                    OutlinedTextField(
                        value = face,
                        onValueChange = { face = it },
                        label = { Text("Face Description") },
                        colors = studioTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = hair,
                        onValueChange = { hair = it },
                        label = { Text("Hairstyle") },
                        colors = studioTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = clothing,
                        onValueChange = { clothing = it },
                        label = { Text("Clothing / Wardrobe") },
                        colors = studioTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = body,
                        onValueChange = { body = it },
                        label = { Text("Body Appearance") },
                        colors = studioTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = personality,
                        onValueChange = { personality = it },
                        label = { Text("Personality") },
                        colors = studioTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = voice,
                        onValueChange = { voice = it },
                        label = { Text("Voice Description") },
                        colors = studioTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = traits,
                        onValueChange = { traits = it },
                        label = { Text("Special Characteristics") },
                        colors = studioTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = genreHint,
                        onValueChange = { genreHint = it },
                        label = { Text("Genre Hint for AI Enhance") },
                        colors = studioTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedButton(
                        onClick = {
                            onEnhance(
                                (initialCharacter ?: CharacterProfile(
                                    name = name.ifBlank { "Unnamed Lead" },
                                    ageCategory = ageCategory,
                                    gender = gender,
                                    faceDescription = face,
                                    hairstyle = hair,
                                    clothing = clothing,
                                    bodyAppearance = body,
                                    personality = personality,
                                    voiceDescription = voice,
                                    specialCharacteristics = traits
                                )).copy(
                                    name = name.ifBlank { "Unnamed Lead" },
                                    ageCategory = ageCategory,
                                    gender = gender,
                                    faceDescription = face,
                                    hairstyle = hair,
                                    clothing = clothing,
                                    bodyAppearance = body,
                                    personality = personality,
                                    voiceDescription = voice,
                                    specialCharacteristics = traits
                                ),
                                genreHint
                            )
                        },
                        enabled = enhanceState !is AiTaskState.Loading,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (enhanceState is AiTaskState.Loading) {
                            CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(8.dp))
                            Text("Filling Profile...")
                        } else {
                            Icon(Icons.Outlined.AutoAwesome, null, Modifier.size(16.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Auto-Fill Profile (Free)")
                        }
                    }
                }
                if (enhanceState is AiTaskState.Error) {
                    item {
                        AiErrorBanner(message = enhanceState.message)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val saved = (initialCharacter ?: CharacterProfile(
                        id = draftId,
                        name = "",
                        ageCategory = "",
                        gender = "",
                        faceDescription = "",
                        hairstyle = "",
                        clothing = "",
                        bodyAppearance = "",
                        personality = "",
                        voiceDescription = "",
                        specialCharacteristics = ""
                    )).copy(
                        name = name.trim().ifBlank { "Unnamed Character" },
                        ageCategory = ageCategory.trim(),
                        gender = gender.trim(),
                        faceDescription = face.trim(),
                        hairstyle = hair.trim(),
                        clothing = clothing.trim(),
                        bodyAppearance = body.trim(),
                        personality = personality.trim(),
                        voiceDescription = voice.trim(),
                        specialCharacteristics = traits.trim(),
                        referenceImagePath = referenceImagePath
                    )
                    onSave(saved)
                },
                modifier = Modifier.testTag("character_save_button")
            ) {
                Text("Save Character")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

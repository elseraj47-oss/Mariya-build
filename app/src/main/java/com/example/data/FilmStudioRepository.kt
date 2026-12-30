package com.example.data

import com.example.data.local.CharacterDao
import com.example.data.local.CharacterEntity
import com.example.data.local.ProjectDao
import com.example.data.local.ProjectEntity
import com.example.data.local.SettingsPreferences
import com.example.data.model.AudioPlan
import com.example.data.model.CharacterProfile
import com.example.data.model.ExternalProviderSettings
import com.example.data.model.FilmJsonCodec
import com.example.data.model.FilmProject
import com.example.data.model.SceneDurationOption
import com.example.data.model.StoryCategory
import com.example.data.model.StoryLanguage
import com.example.data.model.StudioSettings
import com.example.data.model.VideoAspectRatio
import com.example.data.model.VideoPromptPlatform
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class FilmStudioRepository(
    private val projectDao: ProjectDao,
    private val characterDao: CharacterDao,
    private val settingsPreferences: SettingsPreferences
) {
    val projects: Flow<List<FilmProject>> = projectDao.observeAll().map { list ->
        list.map { it.toDomain() }
    }

    val characters: Flow<List<CharacterProfile>> = characterDao.observeAll().map { list ->
        list.map { it.toDomain() }
    }

    val settings: Flow<StudioSettings> = settingsPreferences.settingsFlow

    val providerSettings: Flow<ExternalProviderSettings> = settingsPreferences.providerSettingsFlow

    suspend fun saveProject(project: FilmProject) {
        projectDao.upsert(project.copy(updatedAt = System.currentTimeMillis()).toEntity())
    }

    suspend fun duplicateProject(project: FilmProject): FilmProject {
        val now = System.currentTimeMillis()
        val copy = project.copy(
            id = UUID.randomUUID().toString(),
            title = "${project.title} (Copy)",
            createdAt = now,
            updatedAt = now
        )
        projectDao.upsert(copy.toEntity())
        return copy
    }

    suspend fun deleteProject(id: String) {
        projectDao.deleteById(id)
    }

    suspend fun saveCharacter(character: CharacterProfile) {
        characterDao.upsert(character.copy(updatedAt = System.currentTimeMillis()).toEntity())
    }

    suspend fun deleteCharacter(id: String) {
        characterDao.deleteById(id)
    }

    suspend fun clearAllProjectData() {
        projectDao.deleteAll()
        characterDao.deleteAll()
    }

    suspend fun updateTheme(themeId: String) = settingsPreferences.updateTheme(themeId)
    suspend fun updateLanguage(language: StoryLanguage) = settingsPreferences.updateLanguage(language)
    suspend fun updateVideoRatio(ratio: VideoAspectRatio) = settingsPreferences.updateVideoRatio(ratio)
    suspend fun updateSceneDuration(duration: SceneDurationOption) = settingsPreferences.updateSceneDuration(duration)
    suspend fun updatePromptStyle(platform: VideoPromptPlatform) = settingsPreferences.updatePromptStyle(platform)
    suspend fun updateProviderSettings(config: ExternalProviderSettings) = settingsPreferences.updateProviderSettings(config)

    private fun ProjectEntity.toDomain(): FilmProject = FilmProject(
        id = id,
        title = title,
        category = StoryCategory.fromName(categoryName),
        language = StoryLanguage.fromName(languageName),
        durationMinutes = durationMinutes,
        characterCount = characterCount,
        atmosphere = atmosphere,
        openingHook = openingHook,
        endingStyle = endingStyle,
        narrationStyle = narrationStyle,
        storyContent = storyContent,
        scenes = FilmJsonCodec.decodeScenes(scenesJson),
        dialogues = FilmJsonCodec.decodeDialogues(dialoguesJson),
        videoPrompts = FilmJsonCodec.decodeVideoPrompts(videoPromptsJson),
        attachedCharacterIds = FilmJsonCodec.decodeStringList(attachedCharacterIdsJson),
        audioPlan = AudioPlan.fromJson(audioPlanJson),
        createdAt = createdAt,
        updatedAt = updatedAt
    )

    private fun FilmProject.toEntity(): ProjectEntity = ProjectEntity(
        id = id,
        title = title,
        categoryName = category.displayName,
        isHorror = category.isHorror,
        isMythology = category.isMythology,
        languageName = language.displayName,
        durationMinutes = durationMinutes,
        characterCount = characterCount,
        atmosphere = atmosphere,
        openingHook = openingHook,
        endingStyle = endingStyle,
        narrationStyle = narrationStyle,
        storyContent = storyContent,
        scenesJson = FilmJsonCodec.encodeScenes(scenes),
        dialoguesJson = FilmJsonCodec.encodeDialogues(dialogues),
        videoPromptsJson = FilmJsonCodec.encodeVideoPrompts(videoPrompts),
        attachedCharacterIdsJson = FilmJsonCodec.encodeStringList(attachedCharacterIds),
        audioPlanJson = audioPlan.toJson(),
        createdAt = createdAt,
        updatedAt = updatedAt
    )

    private fun CharacterEntity.toDomain(): CharacterProfile = CharacterProfile(
        id = id,
        name = name,
        ageCategory = ageCategory,
        gender = gender,
        faceDescription = faceDescription,
        hairstyle = hairstyle,
        clothing = clothing,
        bodyAppearance = bodyAppearance,
        personality = personality,
        voiceDescription = voiceDescription,
        specialCharacteristics = specialCharacteristics,
        referenceImagePath = referenceImagePath,
        isFavorite = isFavorite,
        createdAt = createdAt,
        updatedAt = updatedAt
    )

    private fun CharacterProfile.toEntity(): CharacterEntity = CharacterEntity(
        id = id,
        name = name,
        ageCategory = ageCategory,
        gender = gender,
        faceDescription = faceDescription,
        hairstyle = hairstyle,
        clothing = clothing,
        bodyAppearance = bodyAppearance,
        personality = personality,
        voiceDescription = voiceDescription,
        specialCharacteristics = specialCharacteristics,
        referenceImagePath = referenceImagePath,
        isFavorite = isFavorite,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

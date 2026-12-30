package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.ExternalProviderSettings
import com.example.data.model.SceneDurationOption
import com.example.data.model.StoryLanguage
import com.example.data.model.StudioSettings
import com.example.data.model.VideoAspectRatio
import com.example.data.model.VideoPromptPlatform
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.studioDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "mariya_studio_settings"
)

class SettingsPreferences(private val context: Context) {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DEFAULT_LANGUAGE = stringPreferencesKey("default_language")
        val DEFAULT_VIDEO_RATIO = stringPreferencesKey("default_video_ratio")
        val DEFAULT_SCENE_DURATION = stringPreferencesKey("default_scene_duration")
        val DEFAULT_PROMPT_STYLE = stringPreferencesKey("default_prompt_style")
        val VIDEO_PROVIDER_NAME = stringPreferencesKey("video_provider_name")
        val VIDEO_BACKEND_URL = stringPreferencesKey("video_backend_url")
        val MUSIC_BACKEND_URL = stringPreferencesKey("music_backend_url")
        val VOICE_BACKEND_URL = stringPreferencesKey("voice_backend_url")
        val ASSEMBLY_BACKEND_URL = stringPreferencesKey("assembly_backend_url")
    }

    val settingsFlow: Flow<StudioSettings> = context.studioDataStore.data.map { prefs ->
        StudioSettings(
            themeModeId = prefs[Keys.THEME_MODE] ?: "cinema_dark",
            defaultLanguage = StoryLanguage.fromName(prefs[Keys.DEFAULT_LANGUAGE] ?: StoryLanguage.HINDI.displayName),
            defaultVideoRatio = VideoAspectRatio.fromLabel(prefs[Keys.DEFAULT_VIDEO_RATIO] ?: VideoAspectRatio.VERTICAL_9_16.label),
            defaultSceneDuration = SceneDurationOption.fromLabel(prefs[Keys.DEFAULT_SCENE_DURATION] ?: SceneDurationOption.EIGHT_SEC.label),
            defaultPromptStyle = VideoPromptPlatform.fromName(prefs[Keys.DEFAULT_PROMPT_STYLE] ?: VideoPromptPlatform.SEEDANCE_2_5.displayName)
        )
    }

    val providerSettingsFlow: Flow<ExternalProviderSettings> = context.studioDataStore.data.map { prefs ->
        ExternalProviderSettings(
            videoProviderName = prefs[Keys.VIDEO_PROVIDER_NAME] ?: "Seedance 2.5",
            videoBackendUrl = prefs[Keys.VIDEO_BACKEND_URL] ?: "",
            musicBackendUrl = prefs[Keys.MUSIC_BACKEND_URL] ?: "",
            voiceBackendUrl = prefs[Keys.VOICE_BACKEND_URL] ?: "",
            assemblyBackendUrl = prefs[Keys.ASSEMBLY_BACKEND_URL] ?: ""
        )
    }

    suspend fun updateTheme(themeId: String) {
        context.studioDataStore.edit { it[Keys.THEME_MODE] = themeId }
    }

    suspend fun updateLanguage(language: StoryLanguage) {
        context.studioDataStore.edit { it[Keys.DEFAULT_LANGUAGE] = language.displayName }
    }

    suspend fun updateVideoRatio(ratio: VideoAspectRatio) {
        context.studioDataStore.edit { it[Keys.DEFAULT_VIDEO_RATIO] = ratio.label }
    }

    suspend fun updateSceneDuration(duration: SceneDurationOption) {
        context.studioDataStore.edit { it[Keys.DEFAULT_SCENE_DURATION] = duration.label }
    }

    suspend fun updatePromptStyle(platform: VideoPromptPlatform) {
        context.studioDataStore.edit { it[Keys.DEFAULT_PROMPT_STYLE] = platform.displayName }
    }

    suspend fun updateProviderSettings(config: ExternalProviderSettings) {
        context.studioDataStore.edit {
            it[Keys.VIDEO_PROVIDER_NAME] = config.videoProviderName.trim().ifBlank { "Seedance 2.5" }
            it[Keys.VIDEO_BACKEND_URL] = config.videoBackendUrl.trim()
            it[Keys.MUSIC_BACKEND_URL] = config.musicBackendUrl.trim()
            it[Keys.VOICE_BACKEND_URL] = config.voiceBackendUrl.trim()
            it[Keys.ASSEMBLY_BACKEND_URL] = config.assemblyBackendUrl.trim()
        }
    }
}

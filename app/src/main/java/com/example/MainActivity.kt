package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.FilmStudioRepository
import com.example.data.ai.LocalFilmPreProdEngine
import com.example.data.local.FilmDatabase
import com.example.data.local.SettingsPreferences
import com.example.ui.FilmStudioViewModel
import com.example.ui.MariyaStudioApp
import com.example.ui.theme.MariyaFilmStudioTheme
import com.example.ui.theme.StudioThemeMode

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )

        // 100% free on-device database, preferences, and local pre-production studio engine
        val database = FilmDatabase.getInstance(applicationContext)
        val settingsPreferences = SettingsPreferences(applicationContext)
        val repository = FilmStudioRepository(
            projectDao = database.projectDao(),
            characterDao = database.characterDao(),
            settingsPreferences = settingsPreferences
        )
        val preProdEngine = LocalFilmPreProdEngine()
        val viewModelFactory = FilmStudioViewModel.Factory(repository, preProdEngine)
        val viewModel = ViewModelProvider(this, viewModelFactory)[FilmStudioViewModel::class.java]

        setContent {
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val themeMode = StudioThemeMode.fromId(settings.themeModeId)
            MariyaFilmStudioTheme(themeMode = themeMode) {
                MariyaStudioApp(viewModel = viewModel)
            }
        }
    }
}

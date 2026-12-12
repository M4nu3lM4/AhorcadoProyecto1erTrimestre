package com.dam.ahorcado.viewmodel

import com.dam.ahorcado.data.DEFAULT_DARK_THEME
import com.dam.ahorcado.data.DEFAULT_HINTS_ENABLED
import com.dam.ahorcado.data.DEFAULT_SHOW_CATEGORY
import com.dam.ahorcado.data.DEFAULT_WORDS_PER_GAME

data class SettingsUiState(
    val darkTheme: Boolean = DEFAULT_DARK_THEME,
    val wordsPerGame: Int = DEFAULT_WORDS_PER_GAME,
    val hintsEnabled: Boolean = DEFAULT_HINTS_ENABLED,
    val showCategory: Boolean = DEFAULT_SHOW_CATEGORY
)

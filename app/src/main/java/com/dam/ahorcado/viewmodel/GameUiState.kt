package com.dam.ahorcado.viewmodel

data class PlayedWord(val word: String,val guessed: Boolean)

data class GameUiState(
    val hiddendWord: String = "",
    val usedLetters: List<Char> = emptyList(),
    val failures: Int = 0,
    val score: Int = 0,
    val wordNumber: Int = 1,
    val playedWords: List<PlayedWord> = emptyList(),
    val isGameOver: Boolean = false,
    val maxAttempts: Int = 0


)

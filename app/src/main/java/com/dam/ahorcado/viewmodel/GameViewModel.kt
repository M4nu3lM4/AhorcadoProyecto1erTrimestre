package com.dam.ahorcado.viewmodel

import androidx.lifecycle.ViewModel
import com.dam.ahorcado.data.model.Category
import com.dam.ahorcado.data.model.Difficulty
import com.dam.ahorcado.data.words.animalWords
import com.dam.ahorcado.data.words.computerWords
import com.dam.ahorcado.data.words.sportWords
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class GameViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var currentWord= " "
    private var words: Set<String> = emptySet()
    private val usedWords = mutableSetOf<String>()
    private var totalWords = 0
    private var maxAttempts = 0
    private var started = false

    fun startGame(category: Category, difficulty: Difficulty, wordsPerGame: Int) {
        if (started) return
        started = true
        //Si el juego empezó el comienzo pasa a ser true
        totalWords = wordsPerGame
        maxAttempts = difficulty.intentos
        when (category) {
            Category.ANIMALES -> words = animalWords
            Category.INFORMATICA -> words = computerWords
            Category.DEPORTES -> words = sportWords
        }
        usedWords.clear()
        _uiState.value = GameUiState(maxAttempts = maxAttempts)
        nextWord()
    }

    fun nextWord(){
        val available = words.filter { !usedWords.contains(it) }
        val word = available.random()
        usedWords.add(word)
        currentWord = word.uppercase()
        _uiState.value = _uiState.value.copy(
            hiddendWord = hideWord(currentWord,emptyList()),
            usedLetters = emptyList(),
            failures = 0
        )
    }

    fun hideWord(word: String, letters: List<Char>): String {
        var result = ""
        for (c in word) {
            if (letters.contains(c)) {
                result += "$c "
            } else {
                result += "_ "
            }
        }
        return result.trim()
    }

    fun resetGame(){
        started = false
        _uiState.value = GameUiState()

    }
}
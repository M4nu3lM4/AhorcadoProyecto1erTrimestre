package com.dam.ahorcado.viewmodel

import androidx.lifecycle.ViewModel
import com.dam.ahorcado.data.SCORE_INCREASE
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
            hiddenWord = hideWord(currentWord,emptyList()),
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

    fun tryLetter(letter: Char) {
        val current = _uiState.value
        if(current.isGameOver) return

        val l = letter.uppercaseChar()
        if (current.usedLetters.contains(l)) return

        val letters = current.usedLetters + l
        var failures = current.failures

        if (!currentWord.contains(l)) {
            failures++
        }
        val hidden = hideWord(currentWord, letters)

        _uiState.value = current.copy(
            usedLetters = letters,
            hiddenWord = hidden,
            failures = failures
        )

        if (!hidden.contains("_")) {
            wordFinished(true)
        } else if (failures >= maxAttempts) {
            wordFinished(false)
        }

    }

    private fun wordFinished(guessed: Boolean) {
        val current = _uiState.value
        var score = current.score
        if (guessed) {
            val remaining = maxAttempts - current.failures
            score += SCORE_INCREASE + remaining * 5
        }
        val played = current.playedWords + PlayedWord(currentWord, guessed)

        if (current.wordNumber >= totalWords) {
            _uiState.value = current.copy(
                score = score,
                playedWords = played,
                isGameOver = true
            )
        } else {
            _uiState.value = current.copy(
                score = score,
                playedWords = played,
                wordNumber = current.wordNumber + 1
            )
            nextWord()
        }
    }

    fun useHint() {
        val current = _uiState.value
        if (current.isGameOver) return
        if (current.failures >= maxAttempts - 1) return

        val hintLetter = currentWord.firstOrNull { !current.usedLetters.contains(it) }
        if (hintLetter == null) return

        val letters = current.usedLetters + hintLetter
        val hidden = hideWord(currentWord, letters)

        _uiState.value = current.copy(
            usedLetters = letters,
            failures = current.failures + 1,
            hiddenWord = hidden
        )

        if (!hidden.contains("_")) {
            wordFinished(true)
        }
    }

    fun resetGame(){
        started = false
        _uiState.value = GameUiState()

    }
}
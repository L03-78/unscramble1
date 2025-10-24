package com.example.unscramble.ui.theme

import androidx.lifecycle.ViewModel
import com.example.unscramble.data.SCORE_INCREASE
import com.example.unscramble.data.MAX_NO_OF_WORDS
import com.example.unscramble.data.allWords
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class GameViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var usedWords: MutableSet<String> = mutableSetOf()
    private var currentWord: String = ""

    init { resetGame() }

    fun updateUserGuess(guess: String) {
        _uiState.update { it.copy(userGuess = guess, isGuessedWordWrong = false) }
    }

    fun checkUserGuess() {
        val guess = _uiState.value.userGuess
        if (guess.equals(currentWord, ignoreCase = true)) {
            nextWord(_uiState.value.score + SCORE_INCREASE)
        } else {
            _uiState.update { it.copy(isGuessedWordWrong = true) }
        }
    }

    fun skipWord() {
        nextWord(_uiState.value.score)
    }

    private fun nextWord(updatedScore: Int) {
        if (usedWords.size >= MAX_NO_OF_WORDS) {
            _uiState.update { it.copy(score = updatedScore, isGameOver = true, userGuess = "") }
            return
        }

        currentWord = pickUnusedWord()
        val scrambled = shuffleWord(currentWord)

        _uiState.update {
            it.copy(
                currentScrambledWord = scrambled,
                currentWordCount = it.currentWordCount + 1,
                score = updatedScore,
                isGuessedWordWrong = false,
                userGuess = ""
            )
        }
    }

    private fun pickUnusedWord(): String {
        var newWord: String
        do { newWord = allWords.random() } while (usedWords.contains(newWord))
        usedWords.add(newWord)
        return newWord
    }

    private fun shuffleWord(word: String): String {
        val chars = word.toCharArray()
        chars.shuffle()
        while (String(chars) == word) chars.shuffle()
        return String(chars)
    }

    fun resetGame() {
        usedWords.clear()
        currentWord = pickUnusedWord()
        _uiState.value = GameUiState(
            currentScrambledWord = shuffleWord(currentWord),
            currentWordCount = 1,
            score = 0,
            isGuessedWordWrong = false,
            isGameOver = false,
            userGuess = ""
        )
    }
}

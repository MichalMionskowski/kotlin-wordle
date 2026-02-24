package com.meek.wordle.presentation

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

data class GameState(
    val word: String = "",
    val guesses: List<Tile> = List(25) {Tile(' ', TileState.DEFAULT) },
    val currentRow : Int = 0,
    val isGameOver: Boolean = false,
    val isWin: Boolean = false
)

enum class TileState(val color: Color){
    CORRECT(Color.Green), PRESENT(Color.Yellow), ABSENT(Color.Red), DEFAULT(Color.Unspecified)
}
data class Tile(val char: Char, val state: TileState)
class GameViewModel: ViewModel() {

    private val _uiState = MutableStateFlow(GameState(word = "APPLE"))
    val uiState: StateFlow<GameState> = _uiState.stateIn(viewModelScope, SharingStarted.WhileSubscribed(), GameState())


    fun onCharacterInput(char: Char, index: Int) {
        val oldState = _uiState.value.guesses.toMutableList()
        val newState = oldState[index].copy(char = char)
        oldState[index] = newState
        _uiState.update {
            it.copy(
                guesses = oldState
            )
        }
    }


    fun onSubmit(){
        val startIndex = _uiState.value.currentRow * 5
        val word = _uiState.value.guesses.subList(startIndex, startIndex + 5)
        val evaluatedWord = evaluateGuess(word)
        val oldState = _uiState.value.guesses.toMutableList()
        evaluatedWord.forEachIndexed { index, tile ->
            oldState[startIndex + index] = tile
        }

        if(word.map { it.char }.joinToString("") == _uiState.value.word){
            _uiState.update {
                it.copy(
                    guesses = oldState,
                    isGameOver = true,
                    isWin = true
                )
            }
        } else if(_uiState.value.currentRow == 4){
            _uiState.update {
                it.copy(
                    guesses = oldState,
                    isGameOver = true,
                    isWin = false
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    guesses = oldState,
                    currentRow = it.currentRow + 1
                )
            }
        }
    }

    private fun evaluateGuess(guess: List<Tile>): List<Tile> {
        val word = _uiState.value.word
        return guess.mapIndexed { index, tile ->
            when (tile.char) {
                word[index] -> tile.copy(state = TileState.CORRECT)
                in word -> tile.copy(state = TileState.PRESENT)
                else -> tile.copy(state = TileState.ABSENT)
            }
        }
    }
}
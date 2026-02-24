package com.meek.wordle

import android.os.Bundle
import android.widget.GridLayout
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.meek.wordle.presentation.GameState
import com.meek.wordle.presentation.GameViewModel
import com.meek.wordle.presentation.Tile
import com.meek.wordle.ui.theme.WordleTheme

class MainActivity : ComponentActivity() {

    val viewModel: GameViewModel by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WordleTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    val state by viewModel.uiState.collectAsStateWithLifecycle()
                    val buttonEnabled by remember(state.guesses, state.currentRow) {
                        mutableStateOf(state.guesses.subList(state.currentRow * 5, state.currentRow * 5 + 5).all { it.char.isLetter() })
                    }
                    Column {
                        GameGrid(
                            modifier = Modifier.padding(innerPadding), grid = state.guesses,
                            { char, index -> viewModel.onCharacterInput(char, index) })

                        Button(onClick = { viewModel.onSubmit() }, enabled = buttonEnabled) {
                            Text(text = "Submit")
                        }
                        if (state.isGameOver) {
                            Text(
                                text = if (state.isWin) "You Win!" else "Game Over! The word was ${state.word}",
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    @Composable
    fun GameGrid(
        modifier: Modifier, grid: List<Tile>,
        onValueChange: (Char, Int) -> Unit
    ) {
        val focusManager = LocalFocusManager.current
        LazyVerticalGrid(
            modifier = modifier,
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.Center,
            horizontalArrangement = Arrangement.Center,
            columns = GridCells.Fixed(5)
        ) {
            items(grid.size) { index ->
                Box(
                    modifier = Modifier
                        .border(1.dp, color = Color.Black)
                        .background(color = grid[index].state.color),
                    contentAlignment = Alignment.Center
                ) {
                    TextField(
                        value = grid[index].char.toString(),
                        onValueChange = { string ->
                            onValueChange(
                                string.uppercase().trim().lastOrNull()?: ' ',
                                index
                            )
                            focusManager.moveFocus(FocusDirection.Next)
                        },
                        colors = TextFieldDefaults.colors(unfocusedContainerColor = Color.Transparent,
                            focusedContainerColor = Color.Transparent,
                            disabledContainerColor = Color.Transparent),
                        modifier = Modifier.size(70.dp),
                        singleLine = true,
                        maxLines = 1
                    )
                }
            }
        }
    }
}


@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    WordleTheme {
        Greeting("Android")
    }
}
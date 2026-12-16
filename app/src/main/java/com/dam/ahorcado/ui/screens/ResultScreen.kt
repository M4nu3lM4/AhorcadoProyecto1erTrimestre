package com.dam.ahorcado.ui.screens

import android.R.attr.text
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dam.ahorcado.R
import com.dam.ahorcado.ui.theme.AhorcadoTheme
import com.dam.ahorcado.viewmodel.GameViewModel
import com.dam.ahorcado.viewmodel.PlayedWord
import com.dam.ahorcado.viewmodel.SettingsViewModel
import androidx.compose.foundation.lazy.items
@Composable
fun ResultScreen(
    jugador: String,
    puntuacion: Int,
    gameViewModel: GameViewModel,
    onPlayAgain: () -> Unit
) {
    val uiState by gameViewModel.uiState.collectAsState()
    val context = LocalContext.current
    val shareText = stringResource(R.string.result_share_text, jugador, puntuacion)
    val shareTitle = stringResource(R.string.result_share_title)

    ResultContent(
        jugador = jugador,
        puntuacion = puntuacion,
        playedWords = uiState.playedWords,
        onShare = {
            val intent = Intent(Intent.ACTION_SEND)
            intent.type = "text/plain"
            intent.putExtra(Intent.EXTRA_TEXT, shareText)
            context.startActivity(Intent.createChooser(intent, shareTitle))
        },
        onPlayAgain = onPlayAgain
    )
}

@Composable
fun ResultContent(
    jugador: String,
    puntuacion: Int,
    playedWords: List<PlayedWord>,
    onShare: () -> Unit,
    onPlayAgain: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = stringResource(R.string.result_title),
            style = MaterialTheme.typography.headlineMedium
        )
        Text(text = stringResource(R.string.result_player, jugador))
        Text(
            text = stringResource(R.string.result_score, puntuacion),
            style = MaterialTheme.typography.titleLarge
        )
        Text(
            text = stringResource(R.string.result_words_summary),
            style = MaterialTheme.typography.titleMedium
        )

        LazyColumn(modifier = Modifier.weight(1f)) {
            items(playedWords) { played ->
                PlayedWordRow(played)
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Button(onClick = onShare) {
                Text(text = stringResource(R.string.result_share))
            }
            Button(onClick = onPlayAgain) {
                Text(text = stringResource(R.string.result_play_again))
            }
        }
    }
}
@Composable
fun PlayedWordRow(played: PlayedWord) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = played.word)
        if (played.guessed) {
            Text(text = stringResource(R.string.result_guessed))
        } else {
            Text(text = stringResource(R.string.result_failed))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ResultScreenPreview() {
    AhorcadoTheme {
        ResultContent(
            jugador = "Manu",
            puntuacion = 60,
            playedWords = listOf(
                PlayedWord("DOG", true),
                PlayedWord("TIGER", false),
                PlayedWord("FOX", true)
            ),
            onShare = {},
            onPlayAgain = {}
        )
    }
}

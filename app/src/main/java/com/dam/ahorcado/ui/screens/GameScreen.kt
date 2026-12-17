package com.dam.ahorcado.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dam.ahorcado.R
import com.dam.ahorcado.data.model.Category
import com.dam.ahorcado.data.model.Difficulty
import com.dam.ahorcado.ui.theme.AhorcadoTheme
import com.dam.ahorcado.viewmodel.GameUiState
import com.dam.ahorcado.viewmodel.GameViewModel
import com.dam.ahorcado.viewmodel.SettingsViewModel

@Composable
fun GameScreen(
   jugador: String,
   categoria: Category,
   dificultad: Difficulty,
   gameViewModel: GameViewModel,
   settingsViewModel: SettingsViewModel,
   onGameFinished: (Int) -> Unit,
   onAbandon: () -> Unit
) {
   val uiState by gameViewModel.uiState.collectAsState()
   val settings by settingsViewModel.uiState.collectAsState()
   var letter by rememberSaveable { mutableStateOf("") }
   var showDialog by rememberSaveable { mutableStateOf(false) }

   LaunchedEffect(Unit) {
      gameViewModel.startGame(categoria, dificultad, settings.wordsPerGame)
   }

   LaunchedEffect(uiState.isGameOver) {
      if (uiState.isGameOver) {
         onGameFinished(uiState.score)
      }
   }

   GameContent(
      jugador = jugador,
      categoria = categoria,
      uiState = uiState,
      showCategory = settings.showCategory,
      hintsEnabled = settings.hintsEnabled,
      letter = letter,
      onLetterChange = { letter = it },
      onTryLetter = {
         if (letter.isNotEmpty() && !uiState.usedLetters.contains(letter[0].uppercaseChar())) {
            gameViewModel.tryLetter(letter[0])
            letter = ""
         }
      },
      onHint = { gameViewModel.useHint() },
      onAbandonClick = { showDialog = true }
   )

   if (showDialog) {
      AbandonDialog(
         onConfirm = {
            showDialog = false
            onAbandon()
         },
         onDismiss = { showDialog = false }
      )
   }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameContent(
   jugador: String,
   categoria: Category,
   uiState: GameUiState,
   showCategory: Boolean,
   hintsEnabled: Boolean,
   letter: String,
   onLetterChange: (String) -> Unit,
   onTryLetter: () -> Unit,
   onHint: () -> Unit,
   onAbandonClick: () -> Unit
) {
   val attemptsLeft = uiState.maxAttempts - uiState.failures
   val letterUsed = letter.isNotEmpty() &&
           uiState.usedLetters.contains(letter[0].uppercaseChar())

   Column(modifier = Modifier.fillMaxSize()) {
      TopAppBar(
         title = { Text(text = jugador) },
         actions = {
            TextButton(onClick = onAbandonClick) {
               Text(text = stringResource(R.string.game_abandon))
            }
         }
      )

      Column(
         modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
         verticalArrangement = Arrangement.spacedBy(12.dp),
         horizontalAlignment = Alignment.CenterHorizontally
      ) {
         if (showCategory) {
            Text(
               text = stringResource(R.string.game_category, categoryName(categoria))
            )
         }

         Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
         ) {
            Text(text = stringResource(R.string.game_word_number, uiState.wordNumber))
            Text(text = stringResource(R.string.game_score, uiState.score))
         }

         HangmanImage(
            failures = uiState.failures,
            maxAttempts = uiState.maxAttempts
         )

         AttemptsIndicator(
            attemptsLeft = attemptsLeft,
            maxAttempts = uiState.maxAttempts
         )

         HiddenWord(word = uiState.hiddenWord)

         LetterInput(
            letter = letter,
            isError = letterUsed,
            onLetterChange = onLetterChange,
            onTryLetter = onTryLetter
         )

         Text(
            text = stringResource(
               R.string.game_used_letters,
               uiState.usedLetters.joinToString(", ")
            )
         )

         if (hintsEnabled) {
            Button(
               onClick = onHint,
               enabled = uiState.failures < uiState.maxAttempts - 1
            ) {
               Text(text = stringResource(R.string.game_hint))
            }
         }
      }
   }
}

@Composable
fun HangmanImage(failures: Int, maxAttempts: Int) {
   var index = 0
   if (maxAttempts > 0) {
      index = failures * 8 / maxAttempts
   }
   val images = listOf(
      R.drawable.hangman_0,
      R.drawable.hangman_1,
      R.drawable.hangman_2,
      R.drawable.hangman_3,
      R.drawable.hangman_4,
      R.drawable.hangman_5,
      R.drawable.hangman_6,
      R.drawable.hangman_7,
      R.drawable.hangman_8
   )
   Image(
      painter = painterResource(id = images[index]),
      contentDescription = stringResource(R.string.game_hangman_description),
      colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSurface),
      modifier = Modifier.height(200.dp)
   )
}

@Composable
fun AttemptsIndicator(attemptsLeft: Int, maxAttempts: Int) {
   var progress = 0f
   if (maxAttempts > 0) {
      progress = attemptsLeft.toFloat() / maxAttempts
   }
   Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Text(text = stringResource(R.string.game_attempts_left, attemptsLeft))
      LinearProgressIndicator(
         progress = { progress },
         modifier = Modifier.fillMaxWidth()
      )
   }
}

@Composable
fun HiddenWord(word: String) {
   Text(
      text = word,
      style = MaterialTheme.typography.headlineLarge
   )
}

@Composable
fun LetterInput(
   letter: String,
   isError: Boolean,
   onLetterChange: (String) -> Unit,
   onTryLetter: () -> Unit
) {
   Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp)
   ) {
      OutlinedTextField(
         value = letter,
         onValueChange = {
            if (it.length <= 1 && (it.isEmpty() || it[0].isLetter())) {
               onLetterChange(it)
            }
         },
         label = { Text(text = stringResource(R.string.game_letter_label)) },
         isError = isError,
         singleLine = true,
         modifier = Modifier.weight(1f)
      )
      Button(onClick = onTryLetter) {
         Text(text = stringResource(R.string.game_try))
      }
   }
}

@Composable
fun AbandonDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
   AlertDialog(
      onDismissRequest = onDismiss,
      title = { Text(text = stringResource(R.string.game_dialog_title)) },
      text = { Text(text = stringResource(R.string.game_dialog_text)) },
      confirmButton = {
         TextButton(onClick = onConfirm) {
            Text(text = stringResource(R.string.game_abandon))
         }
      },
      dismissButton = {
         TextButton(onClick = onDismiss) {
            Text(text = stringResource(R.string.game_dialog_cancel))
         }
      }
   )
}

@Preview(showBackground = true)
@Composable
fun GameScreenPreview() {
   AhorcadoTheme {
      GameContent(
         jugador = "Manu",
         categoria = Category.ANIMALES,
         uiState = GameUiState(
            hiddenWord = "D _ G",
            usedLetters = listOf('D', 'X'),
            failures = 1,
            score = 40,
            wordNumber = 2,
            maxAttempts = 6
         ),
         showCategory = true,
         hintsEnabled = true,
         letter = "",
         onLetterChange = {},
         onTryLetter = {},
         onHint = {},
         onAbandonClick = {}
      )
   }
}
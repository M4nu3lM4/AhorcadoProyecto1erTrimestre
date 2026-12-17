package com.dam.ahorcado.ui.screens

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dam.ahorcado.R
import com.dam.ahorcado.data.model.Category
import com.dam.ahorcado.data.model.Difficulty
import com.dam.ahorcado.ui.theme.AhorcadoTheme

@Composable
fun HomeScreen(onStartGame: (String, Category, Difficulty) -> Unit) {
    var playerName by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf(Category.ANIMALES) }
    var difficulty by rememberSaveable { mutableStateOf(Difficulty.FACIL) }
    var showError by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = stringResource(R.string.home_title),
            style = MaterialTheme.typography.headlineMedium
        )

        PlayerNameField(
            name = playerName,
            showError = showError,
            onNameChange = {
                playerName = it
                showError = false
            }
        )

        CategorySelector(
            selected = category,
            onSelected = { category = it }
        )

        DifficultyDropdown(
            selected = difficulty,
            onSelected = { difficulty = it }
        )

        Button(
            onClick = {
                if (playerName.isBlank()) {
                    showError = true
                } else {
                    onStartGame(playerName.trim(), category, difficulty)
                }
            }
        ) {
            Text(text = stringResource(R.string.home_play))
        }
    }
}

@Composable
fun PlayerNameField(
    name: String,
    showError: Boolean,
    onNameChange: (String) -> Unit
) {
    OutlinedTextField(
        value = name,
        onValueChange = onNameChange,
        label = { Text(text = stringResource(R.string.home_name_label)) },
        isError = showError,
        supportingText = {
            if (showError) {
                Text(text = stringResource(R.string.home_name_error))
            }
        },
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
fun CategorySelector(
    selected: Category,
    onSelected: (Category) -> Unit
) {
    Column {
        Text(text = stringResource(R.string.home_category))
        for (c in Category.entries) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(
                    selected = (c == selected),
                    onClick = { onSelected(c) }
                )
                Text(text = categoryName(c))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DifficultyDropdown(
    selected: Difficulty,
    onSelected: (Difficulty) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it }
    ) {
        OutlinedTextField(
            value = difficultyName(selected),
            onValueChange = {},
            readOnly = true,
            label = { Text(text = stringResource(R.string.home_difficulty)) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            for (d in Difficulty.entries) {
                DropdownMenuItem(
                    text = { Text(text = difficultyName(d)) },
                    onClick = {
                        onSelected(d)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun categoryName(category: Category): String {
    return when (category) {
        Category.ANIMALES -> stringResource(R.string.category_animals)
        Category.INFORMATICA -> stringResource(R.string.category_computing)
        Category.DEPORTES -> stringResource(R.string.category_sports)
    }
}

@Composable
fun difficultyName(difficulty: Difficulty): String {
    return when (difficulty) {
        Difficulty.FACIL -> stringResource(R.string.difficulty_easy)
        Difficulty.NORMAL -> stringResource(R.string.difficulty_normal)
        Difficulty.DIFICIL -> stringResource(R.string.difficulty_hard)
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    AhorcadoTheme {
        HomeScreen(onStartGame = { _, _, _ -> })
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun HomeScreenDarkPreview() {
    AhorcadoTheme {
        HomeScreen(onStartGame = { _, _, _ -> })
    }
}


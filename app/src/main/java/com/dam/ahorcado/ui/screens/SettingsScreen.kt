package com.dam.ahorcado.ui.screens

package com.dam.ahorcado.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dam.ahorcado.R
import com.dam.ahorcado.ui.theme.AhorcadoTheme
import com.dam.ahorcado.viewmodel.SettingsUiState
import com.dam.ahorcado.viewmodel.SettingsViewModel

@Composable
fun SettingsScreen(settingsViewModel: SettingsViewModel) {
    val settings by settingsViewModel.uiState.collectAsState()

    SettingsContent(
        settings = settings,
        onDarkThemeChange = { settingsViewModel.setDarkTheme(it) },
        onWordsPerGameChange = { settingsViewModel.setWordsPerGame(it) },
        onHintsChange = { settingsViewModel.setHintsEnabled(it) },
        onShowCategoryChange = { settingsViewModel.setShowCategory(it) }
    )
}

@Composable
fun SettingsContent(
    settings: SettingsUiState,
    onDarkThemeChange: (Boolean) -> Unit,
    onWordsPerGameChange: (Int) -> Unit,
    onHintsChange: (Boolean) -> Unit,
    onShowCategoryChange: (Boolean) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = stringResource(R.string.settings_title),
            style = MaterialTheme.typography.headlineMedium
        )

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SwitchRow(
                    text = stringResource(R.string.settings_dark_theme),
                    checked = settings.darkTheme,
                    onCheckedChange = onDarkThemeChange
                )
                SwitchRow(
                    text = stringResource(R.string.settings_hints),
                    checked = settings.hintsEnabled,
                    onCheckedChange = onHintsChange
                )
                WordsPerGameSelector(
                    selected = settings.wordsPerGame,
                    onSelected = onWordsPerGameChange
                )
                CheckboxRow(
                    text = stringResource(R.string.settings_show_category),
                    checked = settings.showCategory,
                    onCheckedChange = onShowCategoryChange
                )
            }
        }
    }
}

@Composable
fun SwitchRow(
    text: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = text)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

@Composable
fun CheckboxRow(
    text: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
        Text(text = text)
    }
}

@Composable
fun WordsPerGameSelector(
    selected: Int,
    onSelected: (Int) -> Unit
) {
    Column {
        Text(text = stringResource(R.string.settings_words_per_game))
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            for (n in listOf(5, 10)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = (n == selected),
                        onClick = { onSelected(n) }
                    )
                    Text(text = n.toString())
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SettingsScreenPreview() {
    AhorcadoTheme {
        SettingsContent(
            settings = SettingsUiState(),
            onDarkThemeChange = {},
            onWordsPerGameChange = {},
            onHintsChange = {},
            onShowCategoryChange = {}
        )
    }
}
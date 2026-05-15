package com.nammakathey.ui.screens.home

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nammakathey.ui.components.LanguageToggle
import com.nammakathey.viewmodel.LanguageViewModel

@Composable
fun HomeScreen(
    languageViewModel: LanguageViewModel,
    onNavigateToDistricts: () -> Unit,
    onNavigateToBadges: () -> Unit
) {
    val language by languageViewModel.languageState.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween
        ) {
            Text(
                text = if (language == "en") "Discover Karnataka's Heroes" else "ಕರ್ನಾಟಕದ ವೀರರನ್ನು ಅನ್ವೇಷಿಸಿ",
                style = MaterialTheme.typography.headlineMedium
            )
            LanguageToggle(currentLanguage = language, onToggle = { languageViewModel.toggleLanguage() })
        }

        Button(
            onClick = onNavigateToDistricts,
            modifier = Modifier.fillMaxWidth().padding(top = 24.dp)
        ) {
            Text(if (language == "en") "Explore Districts" else "ಜಿಲ್ಲೆಗಳನ್ನು ಅನ್ವೇಷಿಸಿ")
        }

        Button(
            onClick = onNavigateToBadges,
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
        ) {
            Text(if (language == "en") "My Badges" else "ನನ್ನ ಬ್ಯಾಡ್ಜ್‌ಗಳು")
        }
    }
}

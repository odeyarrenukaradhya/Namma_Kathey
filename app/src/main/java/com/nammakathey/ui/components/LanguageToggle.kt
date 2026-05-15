package com.nammakathey.ui.components

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
fun LanguageToggle(
    currentLanguage: String,
    onToggle: () -> Unit
) {
    Button(onClick = onToggle) {
        Text(text = if (currentLanguage == "en") "ಕನ್ನಡ" else "EN")
    }
}

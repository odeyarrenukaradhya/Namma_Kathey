package com.nammakathey.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nammakathey.ui.theme.QuizCorrectColor
import com.nammakathey.ui.theme.QuizWrongColor

@Composable
fun QuizCard(
    question: String,
    options: List<String>,
    selectedIndex: Int?,
    correctIndex: Int,
    onOptionSelected: (Int) -> Unit
) {
    Column(modifier = Modifier.padding(16.dp)) {
        Text(
            text = question,
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        
        options.forEachIndexed { index, option ->
            val isSelected = selectedIndex == index
            val isCorrect = index == correctIndex
            
            val buttonColor = if (selectedIndex != null) {
                if (isCorrect) QuizCorrectColor
                else if (isSelected) QuizWrongColor
                else MaterialTheme.colorScheme.surfaceVariant
            } else {
                MaterialTheme.colorScheme.primaryContainer
            }
            
            Button(
                onClick = { if (selectedIndex == null) onOptionSelected(index) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                colors = ButtonDefaults.buttonColors(containerColor = buttonColor)
            ) {
                Text(text = option, color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}

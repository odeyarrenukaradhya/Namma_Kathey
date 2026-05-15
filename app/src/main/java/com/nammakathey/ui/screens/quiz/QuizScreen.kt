package com.nammakathey.ui.screens.quiz

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nammakathey.ui.components.QuizCard
import com.nammakathey.viewmodel.LanguageViewModel
import com.nammakathey.viewmodel.QuizViewModel

@Composable
fun QuizScreen(
    districtId: String,
    heroId: String,
    viewModel: QuizViewModel,
    languageViewModel: LanguageViewModel,
    onNavigateHome: () -> Unit
) {
    LaunchedEffect(districtId, heroId) {
        viewModel.loadQuiz(districtId, heroId)
    }

    val language by languageViewModel.languageState.collectAsState()
    val hero by viewModel.hero.collectAsState()
    val currentIndex by viewModel.currentQuestionIndex.collectAsState()
    val selectedIndex by viewModel.selectedAnswerIndex.collectAsState()
    val quizCompleted by viewModel.quizCompleted.collectAsState()
    val score by viewModel.score.collectAsState()

    if (hero == null) return
    val quizQuestions = hero!!.quizQuestions

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        if (!quizCompleted) {
            if (quizQuestions.isNotEmpty()) {
                val currentQuestion = quizQuestions[currentIndex]
                Text(
                    text = "Question ${currentIndex + 1} of ${quizQuestions.size}",
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
                
                QuizCard(
                    question = currentQuestion.question[language] ?: "",
                    options = currentQuestion.options[language] ?: emptyList(),
                    selectedIndex = selectedIndex,
                    correctIndex = currentQuestion.correctIndex,
                    onOptionSelected = { index ->
                        viewModel.answerQuestion(index)
                    }
                )
            }
        } else {
            // Result Screen
            Text(
                text = "Quiz Completed!",
                style = MaterialTheme.typography.displayLarge,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            Text(
                text = "Score: $score / ${quizQuestions.size}",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            if (score == quizQuestions.size && quizQuestions.isNotEmpty()) {
                Text(
                    text = "Excellent! You unlocked the ${hero?.badgeName?.get(language)} badge!",
                    color = com.nammakathey.ui.theme.QuizCorrectColor,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }

            Button(onClick = { viewModel.resetQuiz() }, modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                Text(if (language == "en") "Try Again" else "ಮತ್ತೆ ಪ್ರಯತ್ನಿಸಿ")
            }
            Button(onClick = onNavigateHome, modifier = Modifier.fillMaxWidth()) {
                Text(if (language == "en") "Go Home" else "ಮುಖಪುಟಕ್ಕೆ ಹೋಗಿ")
            }
        }
    }
}

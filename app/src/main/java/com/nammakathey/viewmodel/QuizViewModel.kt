package com.nammakathey.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.nammakathey.data.model.Hero
import com.nammakathey.data.model.QuizQuestion
import com.nammakathey.data.repository.BadgeRepository
import com.nammakathey.data.repository.HeroRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class QuizViewModel(private val heroRepo: HeroRepository, private val badgeRepo: BadgeRepository) : ViewModel() {
    private val _hero = MutableStateFlow<Hero?>(null)
    val hero: StateFlow<Hero?> = _hero.asStateFlow()

    private val _currentQuestionIndex = MutableStateFlow(0)
    val currentQuestionIndex: StateFlow<Int> = _currentQuestionIndex.asStateFlow()

    private val _score = MutableStateFlow(0)
    val score: StateFlow<Int> = _score.asStateFlow()

    private val _quizCompleted = MutableStateFlow(false)
    val quizCompleted: StateFlow<Boolean> = _quizCompleted.asStateFlow()

    private val _selectedAnswerIndex = MutableStateFlow<Int?>(null)
    val selectedAnswerIndex: StateFlow<Int?> = _selectedAnswerIndex.asStateFlow()

    fun loadQuiz(districtId: String, heroId: String) {
        viewModelScope.launch {
            _hero.value = heroRepo.getHeroById(districtId, heroId)
            resetQuiz()
        }
    }

    fun answerQuestion(index: Int) {
        if (_selectedAnswerIndex.value != null) return // Already answered
        
        _selectedAnswerIndex.value = index
        val isCorrect = _hero.value?.quizQuestions?.get(_currentQuestionIndex.value)?.correctIndex == index
        if (isCorrect) {
            _score.value += 1
        }

        viewModelScope.launch {
            delay(1000)
            val totalQuestions = _hero.value?.quizQuestions?.size ?: 0
            if (_currentQuestionIndex.value < totalQuestions - 1) {
                _currentQuestionIndex.value += 1
                _selectedAnswerIndex.value = null
            } else {
                _quizCompleted.value = true
                if (_score.value == totalQuestions && totalQuestions > 0) {
                    _hero.value?.let { badgeRepo.unlockBadge(it.badgeId) }
                }
            }
        }
    }

    fun resetQuiz() {
        _currentQuestionIndex.value = 0
        _score.value = 0
        _quizCompleted.value = false
        _selectedAnswerIndex.value = null
    }
}

class QuizViewModelFactory(private val heroRepo: HeroRepository, private val badgeRepo: BadgeRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(QuizViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return QuizViewModel(heroRepo, badgeRepo) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

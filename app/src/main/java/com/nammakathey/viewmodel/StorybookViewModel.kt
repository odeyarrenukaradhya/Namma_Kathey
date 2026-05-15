package com.nammakathey.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.nammakathey.data.model.Hero
import com.nammakathey.data.repository.HeroRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class StorybookViewModel(private val repo: HeroRepository) : ViewModel() {
    private val _hero = MutableStateFlow<Hero?>(null)
    val hero: StateFlow<Hero?> = _hero.asStateFlow()

    fun loadStory(districtId: String, heroId: String) {
        viewModelScope.launch {
            _hero.value = repo.getHeroById(districtId, heroId)
        }
    }
}

class StorybookViewModelFactory(private val repo: HeroRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(StorybookViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return StorybookViewModel(repo) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

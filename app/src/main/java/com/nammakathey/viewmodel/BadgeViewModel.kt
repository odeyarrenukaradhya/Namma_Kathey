package com.nammakathey.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.nammakathey.data.model.Hero
import com.nammakathey.data.repository.BadgeRepository
import com.nammakathey.data.repository.HeroRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class BadgeUiModel(
    val hero: Hero,
    val isEarned: Boolean,
    val earnedTimestamp: Long?
)

class BadgeViewModel(private val heroRepo: HeroRepository, private val badgeRepo: BadgeRepository) : ViewModel() {
    private val _badges = MutableStateFlow<List<BadgeUiModel>>(emptyList())
    val badges: StateFlow<List<BadgeUiModel>> = _badges.asStateFlow()

    private val _earnedCount = MutableStateFlow(0)
    val earnedCount: StateFlow<Int> = _earnedCount.asStateFlow()
    
    private val _totalCount = MutableStateFlow(0)
    val totalCount: StateFlow<Int> = _totalCount.asStateFlow()

    fun loadBadges() {
        viewModelScope.launch {
            val districts = heroRepo.getAllDistricts()
            val allHeroes = districts.flatMap { it.heroes }
            val badgeModels = allHeroes.map { hero ->
                val isEarned = badgeRepo.hasBadge(hero.badgeId)
                val timestamp = badgeRepo.getBadgeTimestamp(hero.badgeId)
                BadgeUiModel(hero, isEarned, timestamp)
            }
            _badges.value = badgeModels
            _earnedCount.value = badgeModels.count { it.isEarned }
            _totalCount.value = badgeModels.size
        }
    }
}

class BadgeViewModelFactory(private val heroRepo: HeroRepository, private val badgeRepo: BadgeRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(BadgeViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return BadgeViewModel(heroRepo, badgeRepo) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

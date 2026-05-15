package com.nammakathey.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.nammakathey.data.model.District
import com.nammakathey.data.repository.HeroRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DistrictViewModel(private val repo: HeroRepository) : ViewModel() {
    private val _districts = MutableStateFlow<List<District>>(emptyList())
    val districts: StateFlow<List<District>> = _districts.asStateFlow()

    init { 
        viewModelScope.launch { _districts.value = repo.getAllDistricts() } 
    }
}

class DistrictViewModelFactory(private val repo: HeroRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DistrictViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return DistrictViewModel(repo) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

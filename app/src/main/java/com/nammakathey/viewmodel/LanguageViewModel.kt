package com.nammakathey.viewmodel

import android.content.Context
import android.content.SharedPreferences
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class LanguageViewModel(context: Context) : ViewModel() {
    private val prefs: SharedPreferences = context.getSharedPreferences("lang_pref", Context.MODE_PRIVATE)
    
    private val _languageState = MutableStateFlow(prefs.getString("lang", "en") ?: "en")
    val languageState: StateFlow<String> = _languageState.asStateFlow()

    fun toggleLanguage() {
        val newLang = if (_languageState.value == "en") "kn" else "en"
        prefs.edit().putString("lang", newLang).apply()
        _languageState.value = newLang
    }
}

class LanguageViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LanguageViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return LanguageViewModel(context) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

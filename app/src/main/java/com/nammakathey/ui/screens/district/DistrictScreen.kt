package com.nammakathey.ui.screens.district

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nammakathey.ui.components.DistrictCard
import com.nammakathey.ui.theme.DistrictColors
import com.nammakathey.viewmodel.DistrictViewModel
import com.nammakathey.viewmodel.LanguageViewModel

@Composable
fun DistrictScreen(
    viewModel: DistrictViewModel,
    languageViewModel: LanguageViewModel,
    onNavigateToHeroes: (String) -> Unit
) {
    val districts by viewModel.districts.collectAsState()
    val language by languageViewModel.languageState.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            text = if (language == "en") "Districts" else "ಜಿಲ್ಲೆಗಳು",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        
        LazyVerticalGrid(columns = GridCells.Fixed(2)) {
            itemsIndexed(districts) { index, district ->
                val districtName = district.districtName[language] ?: "Unknown"
                DistrictCard(
                    name = districtName,
                    heroCount = district.heroes.size,
                    color = DistrictColors[index % DistrictColors.size],
                    onClick = { onNavigateToHeroes(district.districtId) }
                )
            }
        }
    }
}

package com.nammakathey.ui.screens.badge

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nammakathey.ui.components.BadgeCard
import com.nammakathey.viewmodel.BadgeViewModel
import com.nammakathey.viewmodel.LanguageViewModel

@Composable
fun BadgeScreen(
    viewModel: BadgeViewModel,
    languageViewModel: LanguageViewModel
) {
    LaunchedEffect(Unit) {
        viewModel.loadBadges()
    }

    val language by languageViewModel.languageState.collectAsState()
    val badges by viewModel.badges.collectAsState()
    val earnedCount by viewModel.earnedCount.collectAsState()
    val totalCount by viewModel.totalCount.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            text = "${if (language == "en") "Badges Earned" else "ಗಳಿಸಿದ ಬ್ಯಾಡ್ಜ್‌ಗಳು"}: $earnedCount / $totalCount",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        LazyVerticalGrid(columns = GridCells.Adaptive(100.dp)) {
            items(badges) { badgeModel ->
                BadgeCard(
                    title = badgeModel.hero.badgeName[language] ?: "",
                    isEarned = badgeModel.isEarned,
                    onClick = { /* Could show a bottom sheet */ }
                )
            }
        }
    }
}

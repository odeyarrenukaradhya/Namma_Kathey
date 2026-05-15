package com.nammakathey.ui.screens.hero

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nammakathey.ui.components.HeroCard
import com.nammakathey.viewmodel.DistrictViewModel
import com.nammakathey.viewmodel.LanguageViewModel

@Composable
fun HeroListScreen(
    districtId: String,
    viewModel: DistrictViewModel,
    languageViewModel: LanguageViewModel,
    onNavigateToHeroProfile: (String) -> Unit
) {
    val districts by viewModel.districts.collectAsState()
    val district = districts.find { it.districtId == districtId }
    val language by languageViewModel.languageState.collectAsState()

    if (district == null) return

    val districtName = district.districtName[language] ?: ""

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            text = "${if (language == "en") "Heroes of" else "ವೀರರು"} $districtName",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        
        LazyColumn {
            items(district.heroes) { hero ->
                val heroName = hero.heroName[language] ?: ""
                HeroCard(
                    name = heroName,
                    onClick = { onNavigateToHeroProfile(hero.heroId) }
                )
            }
        }
    }
}

// And the Hero Profile itself
@Composable
fun HeroProfileScreen(
    districtId: String,
    heroId: String,
    viewModel: com.nammakathey.viewmodel.HeroViewModel,
    languageViewModel: LanguageViewModel,
    onNavigateToStory: () -> Unit,
    onNavigateToMemorial: () -> Unit
) {
    LaunchedEffect(districtId, heroId) {
        viewModel.loadHero(districtId, heroId)
    }

    val hero by viewModel.hero.collectAsState()
    val language by languageViewModel.languageState.collectAsState()

    if (hero == null) return

    val heroName = hero!!.heroName[language] ?: ""
    val bio = hero!!.shortBio[language] ?: ""

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(text = heroName, style = MaterialTheme.typography.displayLarge)
        Text(text = bio, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(vertical = 16.dp))
        
        androidx.compose.material3.Button(onClick = onNavigateToStory, modifier = Modifier.padding(top = 8.dp)) {
            Text(if (language == "en") "Read Story" else "ಕಥೆಯನ್ನ ಓದಿ")
        }

        if (hero!!.memorial != null) {
            androidx.compose.material3.Button(onClick = onNavigateToMemorial, modifier = Modifier.padding(top = 8.dp)) {
                Text(if (language == "en") "Find Memorial" else "ಸ್ಮಾರಕವನ್ನು ಹುಡುಕಿ")
            }
        }
    }
}

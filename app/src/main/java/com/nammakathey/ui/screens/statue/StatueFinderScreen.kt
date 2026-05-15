package com.nammakathey.ui.screens.statue

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.google.android.gms.location.LocationServices
import com.nammakathey.viewmodel.HeroViewModel
import com.nammakathey.viewmodel.LanguageViewModel
import kotlin.math.*

fun calculateDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val r = 6371 // Earth radius in km
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)
    val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2) * sin(dLon / 2)
    val c = 2 * atan2(sqrt(a), sqrt(1 - a))
    return r * c
}

@SuppressLint("MissingPermission")
@Composable
fun StatueFinderScreen(
    districtId: String,
    heroId: String,
    viewModel: HeroViewModel,
    languageViewModel: LanguageViewModel
) {
    val context = LocalContext.current
    val hero by viewModel.hero.collectAsState()
    val language by languageViewModel.languageState.collectAsState()
    
    var hasLocationPermission by remember { mutableStateOf(false) }
    var locationError by remember { mutableStateOf(false) }
    var distanceKm by remember { mutableStateOf<Double?>(null) }
    
    val locationPermissionRequest = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasLocationPermission = isGranted
        locationError = !isGranted
    }

    LaunchedEffect(Unit) {
        locationPermissionRequest.launch(Manifest.permission.ACCESS_FINE_LOCATION)
    }

    LaunchedEffect(districtId, heroId) {
        viewModel.loadHero(districtId, heroId)
    }

    LaunchedEffect(hasLocationPermission, hero?.memorial) {
        if (hasLocationPermission && hero?.memorial != null) {
            val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                if (location != null) {
                    val mem = hero!!.memorial!!
                    distanceKm = calculateDistance(location.latitude, location.longitude, mem.latitude, mem.longitude)
                }
            }
        }
    }

    if (hero == null) return

    val memorial = hero!!.memorial

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        if (!hasLocationPermission) {
            Text(if (language == "en") "Please enable location to find this memorial" else "ದಯವಿಟ್ಟು ಸ್ಮಾರಕವನ್ನು ಹುಡುಕಲು ಸ್ಥಳವನ್ನು ಸಕ್ರಿಯಗೊಳಿಸಿ", style = MaterialTheme.typography.bodyLarge)
            Button(onClick = { locationPermissionRequest.launch(Manifest.permission.ACCESS_FINE_LOCATION) }, modifier = Modifier.padding(top = 16.dp)) {
                Text(if (language == "en") "Request Permission" else "ಅನುಮತಿ ವಿನಂತಿಸಿ")
            }
        } else {
            if (memorial != null) {
                Text(
                    text = hero!!.heroName[language] ?: "",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                Text(
                    text = memorial.name[language] ?: "",
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
                
                if (distanceKm != null) {
                    Text(
                        text = "Distance: ${String.format("%.1f", distanceKm)} km",
                        style = MaterialTheme.typography.bodyLarge
                    )
                } else {
                    CircularProgressIndicator(modifier = Modifier.padding(16.dp))
                }

                Button(
                    onClick = {
                        val uri = Uri.parse("google.navigation:q=${memorial.latitude},${memorial.longitude}")
                        val intent = Intent(Intent.ACTION_VIEW, uri)
                        context.startActivity(intent)
                    },
                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
                ) {
                    Text(if (language == "en") "Open in Maps" else "ಮ್ಯಾಪ್ಸ್‌ನಲ್ಲಿ ತೆರೆಯಿರಿ")
                }
            } else {
                Text("No memorial mapped for this hero.")
            }
        }
    }
}

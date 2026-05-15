package com.nammakathey.ui.screens.storybook

import android.speech.tts.TextToSpeech
import android.widget.FrameLayout
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import androidx.viewpager2.widget.ViewPager2
import com.nammakathey.data.model.Hero
import com.nammakathey.viewmodel.LanguageViewModel
import com.nammakathey.viewmodel.StorybookViewModel
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun StorybookScreen(
    districtId: String,
    heroId: String,
    viewModel: StorybookViewModel,
    languageViewModel: LanguageViewModel,
    onNavigateToQuiz: () -> Unit
) {
    val context = LocalContext.current
    val activity = context as? FragmentActivity ?: return
    
    LaunchedEffect(districtId, heroId) {
        viewModel.loadStory(districtId, heroId)
    }

    val hero by viewModel.hero.collectAsState()
    val language by languageViewModel.languageState.collectAsState()
    
    var tts by remember { mutableStateOf<TextToSpeech?>(null) }
    var isTtsReady by remember { mutableStateOf(false) }

    DisposableEffect(language) {
        tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val locale = if (language == "kn") Locale("kn", "IN") else Locale.ENGLISH
                tts?.language = locale
                isTtsReady = true
            }
        }
        onDispose {
            tts?.stop()
            tts?.shutdown()
        }
    }

    if (hero == null) return

    val pages = hero!!.storyPages
    var currentPage by remember { mutableIntStateOf(0) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    if (isTtsReady && currentPage < pages.size) {
                        val text = pages[currentPage].text[language] ?: ""
                        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
                    }
                },
                modifier = Modifier.size(56.dp)
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = "Play Audio")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            Box(modifier = Modifier.weight(1f)) {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { ctx ->
                        FrameLayout(ctx).apply {
                            val viewPager = ViewPager2(ctx).apply {
                                id = View.generateViewId()
                                adapter = object : FragmentStateAdapter(activity) {
                                    override fun getItemCount(): Int = pages.size
                                    override fun createFragment(position: Int): androidx.fragment.app.Fragment {
                                        val page = pages[position]
                                        return StoryPageFragment.newInstance(
                                            page.imageRes,
                                            page.text[language] ?: "",
                                            position,
                                            pages.size
                                        )
                                    }
                                }
                                registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
                                    override fun onPageSelected(position: Int) {
                                        super.onPageSelected(position)
                                        currentPage = position
                                        tts?.stop() // Stop reading when page turns
                                    }
                                })
                            }
                            addView(viewPager, FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT)
                        }
                    },
                    update = { view ->
                        // In real scenario, update adapter if language changes
                        val vp = view.getChildAt(0) as ViewPager2
                        vp.adapter?.notifyDataSetChanged()
                    }
                )
            }
            
            if (currentPage == pages.size - 1) {
                Button(
                    onClick = onNavigateToQuiz,
                    modifier = Modifier.fillMaxWidth().padding(16.dp)
                ) {
                    Text(if (language == "en") "Take Quiz" else "ರಸಪ್ರಶ್ನೆ ತೆಗೆದುಕೊಳ್ಳಿ")
                }
            }
        }
    }
}

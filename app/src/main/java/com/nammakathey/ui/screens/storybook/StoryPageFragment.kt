package com.nammakathey.ui.screens.storybook

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.Fragment
import com.nammakathey.ui.components.StoryPageCard

class StoryPageFragment : Fragment() {
    
    companion object {
        fun newInstance(imageRes: String, text: String, pageIndex: Int, totalPages: Int): StoryPageFragment {
            val fragment = StoryPageFragment()
            val args = Bundle().apply {
                putString("imageRes", imageRes)
                putString("text", text)
                putInt("pageIndex", pageIndex)
                putInt("totalPages", totalPages)
            }
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return ComposeView(requireContext()).apply {
            setContent {
                val imageRes = arguments?.getString("imageRes") ?: ""
                val text = arguments?.getString("text") ?: ""
                val pageIndex = arguments?.getInt("pageIndex") ?: 0
                val totalPages = arguments?.getInt("totalPages") ?: 1
                
                StoryPageCard(
                    imageResName = imageRes,
                    text = text,
                    pageNumber = pageIndex + 1,
                    totalPages = totalPages
                )
            }
        }
    }
}

package com.nammakathey.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nammakathey.ui.theme.BadgeGoldColor

@Composable
fun BadgeCard(
    title: String,
    isEarned: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .padding(8.dp)
            .size(100.dp)
            .background(
                color = if (isEarned) BadgeGoldColor else Color.LightGray,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (isEarned) {
            Text(text = title, fontWeight = FontWeight.Bold, color = Color.White)
        } else {
            Text(text = "?", fontWeight = FontWeight.Bold, color = Color.DarkGray)
        }
    }
}

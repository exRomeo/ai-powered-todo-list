package com.example.todo.modules.addedit.frameworksndrivers.ui.screen.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun ColorPicker(
    selectedColorCode: String,
    onColorSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = listOf(
        "#FF202124", // Dark grey
        "#FFD32F2F", // Red
        "#FF1976D2", // Blue
        "#FF388E3C", // Green
        "#FFFBC02D", // Yellow
        "#FF7B1FA2"  // Purple
    )
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        colors.forEach { hex ->
            val color = try { Color(android.graphics.Color.parseColor(hex)) } catch (e: Exception) { Color.Gray }
            val isSelected = selectedColorCode == hex

            Box(
                modifier = Modifier
                    .size(38.dp)
                    .scale(if (isSelected) 1.15f else 1f)
                    .clip(CircleShape)
                    .clickable { onColorSelected(hex) }
                    .then(
                        if (isSelected) {
                            Modifier
                                .border(2.5.dp, MaterialTheme.colorScheme.primary, CircleShape)
                                .padding(2.5.dp)
                                .border(3.dp, MaterialTheme.colorScheme.surface, CircleShape)
                                .padding(3.dp)
                        } else Modifier
                    )
                    .background(color, CircleShape)
            )
        }
    }
}

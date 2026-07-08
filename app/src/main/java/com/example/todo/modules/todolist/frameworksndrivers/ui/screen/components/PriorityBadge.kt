package com.example.todo.modules.todolist.frameworksndrivers.ui.screen.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.todo.common.entity.models.Priority
import com.example.todo.common.ui.theme.PriorityHigh
import com.example.todo.common.ui.theme.PriorityMedium
import com.example.todo.common.ui.theme.PriorityLow

@Composable
fun PriorityBadge(priority: Priority, modifier: Modifier = Modifier) {
    val color = when (priority) {
        Priority.HIGH -> PriorityHigh
        Priority.MEDIUM -> PriorityMedium
        Priority.LOW -> PriorityLow
    }

    val shape = RoundedCornerShape(6.dp)

    if (priority == Priority.HIGH) {
        val infiniteTransition = rememberInfiniteTransition()
        val ringWidth by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 5f,
            animationSpec = infiniteRepeatable(
                animation = tween(2500, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Restart
            )
        )
        val ringAlpha by infiniteTransition.animateFloat(
            initialValue = 0.4f,
            targetValue = 0f,
            animationSpec = infiniteRepeatable(
                animation = tween(2500, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Restart
            )
        )

        Box(
            modifier = modifier.drawBehind {
                val strokeWidth = ringWidth.dp.toPx()
                if (strokeWidth > 0) {
                    drawRoundRect(
                        color = color.copy(alpha = ringAlpha),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(6.dp.toPx() + strokeWidth/2),
                        style = Stroke(width = strokeWidth)
                    )
                }
            }
        ) {
            BadgeContent(priority.name, color, shape)
        }
    } else {
        BadgeContent(priority.name, color, shape, modifier)
    }
}

@Composable
private fun BadgeContent(name: String, color: Color, shape: RoundedCornerShape, modifier: Modifier = Modifier) {
    Text(
        text = name.uppercase(),
        color = color,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        modifier = modifier
            .background(color.copy(alpha = 0.12f), shape)
            .padding(horizontal = 7.dp, vertical = 2.dp)
    )
}

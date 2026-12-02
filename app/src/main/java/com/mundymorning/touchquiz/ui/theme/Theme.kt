package com.mundymorning.touchquiz.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val QuizColors = lightColorScheme(
    primary = Color(0xFF2E7D32), // deep green, consistent with Touch family
    secondary = Color(0xFFE64A19), // tomato accent
    tertiary = Color(0xFF1565C0)
)

@Composable
fun TouchQuizTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = QuizColors, content = content)
}

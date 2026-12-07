// QuizQuestTheme: applies our colours, typography and shapes, with dark mode support (Unit V: Material Design, themes, shapes).
package com.example.quizquest.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = Indigo600,
    onPrimary = Color.White,
    primaryContainer = Indigo100,
    onPrimaryContainer = Indigo950,
    secondary = Teal700,
    secondaryContainer = Teal100,
    onSecondaryContainer = Teal950,
    tertiary = Amber500
)

private val DarkColors = darkColorScheme(
    primary = Indigo300,
    onPrimary = Indigo950,
    primaryContainer = Indigo800,
    onPrimaryContainer = Indigo100,
    secondary = Teal300,
    secondaryContainer = Teal800,
    onSecondaryContainer = Teal100,
    tertiary = Amber300
)

val QuizShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp)
)

// No dynamic colour on purpose, so our custom palette is always visible.
@Composable
fun QuizQuestTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography,
        shapes = QuizShapes,
        content = content
    )
}

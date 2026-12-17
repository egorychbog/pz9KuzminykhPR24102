package com.egorychbog.pz9calculator.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val CalculatorDarkScheme = darkColorScheme(
    primary = AccentOrange,
    onPrimary = MainText,
    secondary = FunctionButton,
    background = Background,
    onBackground = MainText,
    surface = SurfaceDark,
    onSurface = MainText,
    onSurfaceVariant = SecondaryText
)

@Composable
fun Pz9CalculatorTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CalculatorDarkScheme,
        content = content
    )
}

package com.netanel.bond.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.colorResource
import com.netanel.bond.R

/** Colours come from `colors.xml`, so XML screens and Compose screens always match. */
@Composable
fun BondTheme(content: @Composable () -> Unit) {
    val base = if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme()
    val colors = base.copy(
        primary = colorResource(R.color.primary),
        onPrimary = colorResource(R.color.on_primary),
        background = colorResource(R.color.background),
        onBackground = colorResource(R.color.on_background),
        surface = colorResource(R.color.background),
        onSurface = colorResource(R.color.on_background),
        onSurfaceVariant = colorResource(R.color.on_surface_variant),
        surfaceContainer = colorResource(R.color.surface_container),
    )
    MaterialTheme(colorScheme = colors, content = content)
}

@Composable
fun brandGradient(): Brush = Brush.horizontalGradient(
    listOf(
        colorResource(R.color.brand_gradient_start),
        colorResource(R.color.brand_gradient_end),
    ),
)

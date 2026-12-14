package com.smartbite.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

val SmartBiteLightColorScheme = lightColorScheme(
    primary = RedPink,
    onPrimary = WhiteBg,
    primaryContainer = SoftPink,
    onPrimaryContainer = BrownPod,
    secondary = SweetPink,
    onSecondary = WhiteBg,
    secondaryContainer = SoftPink,
    onSecondaryContainer = BrownPod,
    tertiary = NearBlack,
    onTertiary = WhiteBg,
    background = WhiteBg,
    onBackground = BrownPod,
    surface = WhiteBg,
    onSurface = BrownPod,
    surfaceVariant = SoftPink,
    onSurfaceVariant = BrownPod,
    outline = SweetPink,
    outlineVariant = SoftPink
)

@Composable
fun SmartBiteTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SmartBiteLightColorScheme,
        typography = SmartBiteTypography,
        content = content
    )
}

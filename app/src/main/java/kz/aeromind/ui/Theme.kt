package kz.aeromind.ui

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Graphite = Color(0xFF0B1814)
val Surface = Color(0xFF13251F)
val SurfaceHigh = Color(0xFF1B342C)
val Accent = Color(0xFF1F5446)
val AccentLine = Color(0xFF2F7A62)
val Mint = Color(0xFF9BE3BB)
val OnMint = Color(0xFF07251A)
val TextMain = Color(0xFFEFF6F2)
val TextMuted = Color(0xFFA3B5AD)
val Warning = Color(0xFFF5B266)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AeroTheme(content: @Composable () -> Unit) {
    MaterialExpressiveTheme(
        colorScheme = darkColorScheme(
            primary = Mint,
            onPrimary = OnMint,
            primaryContainer = Accent,
            onPrimaryContainer = TextMain,
            background = Graphite,
            onBackground = TextMain,
            surface = Graphite,
            onSurface = TextMain,
            surfaceVariant = SurfaceHigh,
            onSurfaceVariant = TextMuted,
            surfaceContainerLowest = Graphite,
            surfaceContainerLow = Surface,
            surfaceContainer = Surface,
            surfaceContainerHigh = SurfaceHigh,
            surfaceContainerHighest = SurfaceHigh,
            secondary = Mint,
            secondaryContainer = Accent,
            onSecondaryContainer = TextMain,
            outline = Color(0xFF3B5A4F),
            outlineVariant = Color(0xFF25423A),
        ),
        motionScheme = MotionScheme.expressive(),
        content = content,
    )
}

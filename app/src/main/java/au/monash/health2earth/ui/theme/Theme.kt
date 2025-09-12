package au.monash.health2earth.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// ---- Brand colours ----
private val BrandGreen = Color(0xFF2E7D32)           // primary
private val BrandGreenContainer = Color(0xFFE8F5E9)  // primaryContainer
private val BrandOnPrimary = Color.White
private val BrandOnContainer = Color(0xFF0F2D12)

private val Surface = Color(0xFFF7FAF7)
private val SurfaceVariant = Color(0xFFE7EFE7)
private val Outline = Color(0xFFB7C8B8)
private val Tertiary = Color(0xFF388E3C)

private val LightColors = lightColorScheme(
    primary = BrandGreen,
    onPrimary = BrandOnPrimary,
    primaryContainer = BrandGreenContainer,
    onPrimaryContainer = BrandOnContainer,
    secondary = Color(0xFF4CAF50),
    onSecondary = Color.White,
    tertiary = Tertiary,
    onTertiary = Color.White,
    surface = Surface,
    surfaceVariant = SurfaceVariant,
    onSurface = Color(0xFF1B1B1B),
    onSurfaceVariant = Color(0xFF4A5A4A),
    outline = Outline,
)

@Composable
fun Health2EarthTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = Typography, // 你项目已有的
        content = content
    )
}

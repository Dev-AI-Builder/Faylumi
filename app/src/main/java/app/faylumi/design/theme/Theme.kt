package app.faylumi.design.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import app.faylumi.design.typography.FaylumiTypography

private val LightColorScheme = lightColorScheme(
    primary = FaylumiTealDeep,
    onPrimary = FaylumiWhite,
    primaryContainer = FaylumiTealContainerLight,
    onPrimaryContainer = FaylumiTextDark,
    secondary = FaylumiPeach,
    onSecondary = FaylumiTextDark,
    tertiary = FaylumiLavender,
    onTertiary = FaylumiTextDark,
    background = FaylumiCream,
    onBackground = FaylumiTextDark,
    surface = FaylumiWhite,
    onSurface = FaylumiTextDark,
    surfaceVariant = FaylumiSurfaceVariantLight,
    onSurfaceVariant = FaylumiTextSecondaryLight,
    outline = FaylumiOutlineLight,
    error = FaylumiErrorLight,
    onError = FaylumiWhite,
    errorContainer = FaylumiErrorContainerLight,
    onErrorContainer = FaylumiTextDark
)

private val DarkColorScheme = darkColorScheme(
    primary = FaylumiTeal,
    onPrimary = FaylumiTextDark,
    primaryContainer = FaylumiTealContainerDark,
    onPrimaryContainer = FaylumiTextLight,
    secondary = FaylumiPeach,
    onSecondary = FaylumiTextDark,
    tertiary = FaylumiLavender,
    onTertiary = FaylumiTextDark,
    background = FaylumiDarkBackground,
    onBackground = FaylumiTextLight,
    surface = FaylumiDarkSurface,
    onSurface = FaylumiTextLight,
    surfaceVariant = FaylumiDarkSurfaceVariant,
    onSurfaceVariant = FaylumiTextSecondaryDark,
    outline = FaylumiOutlineDark,
    error = FaylumiErrorDark,
    onError = FaylumiTextDark,
    errorContainer = FaylumiErrorContainerDark,
    onErrorContainer = FaylumiTextLight
)

val FaylumiShapes = Shapes(
    small = RoundedCornerShape(FaylumiDimens.SmallSpacing),
    medium = RoundedCornerShape(FaylumiDimens.StandardCardRadius),
    large = RoundedCornerShape(FaylumiDimens.LargeCardRadius)
)

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

@Composable
fun FaylumiTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val useDarkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    MaterialTheme(
        colorScheme = if (useDarkTheme) DarkColorScheme else LightColorScheme,
        typography = FaylumiTypography,
        shapes = FaylumiShapes,
        content = content
    )
}

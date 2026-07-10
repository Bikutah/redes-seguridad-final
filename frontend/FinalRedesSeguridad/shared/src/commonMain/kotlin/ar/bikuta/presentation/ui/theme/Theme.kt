package ar.bikuta.presentation.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

private val AppColorScheme = darkColorScheme(
    background = AppBg,
    surface = AppSurface,
    surfaceVariant = AppSurfaceAlt,
    outline = AppBorder,
    onBackground = AppTextPrimary,
    onSurface = AppTextPrimary,
    onSurfaceVariant = AppTextSecondary,
    primary = AppSecure,
    onPrimary = AppWhite,
    error = AppError,
    onError = AppWhite
)

val customColors = AppColors(
    secure = AppSecure,
    secureBg = AppSecureBg,
    secureBorder = AppSecureBorder,
    insecure = AppInsecure,
    insecureBg = AppInsecureBg,
    insecureBorder = AppInsecureBorder,
    success = AppSuccess,
    successBg = AppSuccessBg,
    warning = AppWarning,
    warningBg = AppWarningBg,
    errorBg = AppErrorBg
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    CompositionLocalProvider(
        LocalAppColors provides customColors
    ) {
        MaterialTheme(
            colorScheme = AppColorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}

package ar.bikuta.presentation.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Paleta base del diseño HTML (Modo oscuro por defecto para esta app)
val AppBg = Color(0xFF0B1220)
val AppSurface = Color(0xFF121A2B)
val AppSurfaceAlt = Color(0xFF1A2438)
val AppBorder = Color(0xFF263048)

val AppTextPrimary = Color(0xFFE7ECF5)
val AppTextSecondary = Color(0xFF9AA6BE)
val AppTextMuted = Color(0xFF6B7690)

val AppWhite = Color(0xFFFFFFFF)

// Colores Semánticos
val AppSecure = Color(0xFF14B8A6)
val AppSecureBg = Color(0xFF0F2E2C)
val AppSecureBorder = Color(0xFF1E5A54)

val AppInsecure = Color(0xFFEF4444)
val AppInsecureBg = Color(0xFF3A1414)
val AppInsecureBorder = Color(0xFF6B2323)

val AppSuccess = Color(0xFF22C55E)
val AppSuccessBg = Color(0xFF12301D)

val AppWarning = Color(0xFFF59E0B)
val AppWarningBg = Color(0xFF3A2A0C)

val AppError = Color(0xFFEF4444)
val AppErrorBg = Color(0xFF3A1414)

/**
 * Clase que encapsula los colores custom de la app que no encajan directamente
 * en los tokens de MaterialTheme.colorScheme.
 */
@Immutable
data class AppColors(
    val secure: Color,
    val secureBg: Color,
    val secureBorder: Color,
    val insecure: Color,
    val insecureBg: Color,
    val insecureBorder: Color,
    val success: Color,
    val successBg: Color,
    val warning: Color,
    val warningBg: Color,
    val errorBg: Color
)

val LocalAppColors = staticCompositionLocalOf {
    AppColors(
        secure = Color.Unspecified,
        secureBg = Color.Unspecified,
        secureBorder = Color.Unspecified,
        insecure = Color.Unspecified,
        insecureBg = Color.Unspecified,
        insecureBorder = Color.Unspecified,
        success = Color.Unspecified,
        successBg = Color.Unspecified,
        warning = Color.Unspecified,
        warningBg = Color.Unspecified,
        errorBg = Color.Unspecified
    )
}

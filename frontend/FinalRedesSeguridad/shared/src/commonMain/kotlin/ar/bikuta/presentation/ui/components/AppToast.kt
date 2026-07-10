package ar.bikuta.presentation.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ar.bikuta.presentation.ui.theme.LocalAppColors

enum class AppToastTipo { Exito, Error, Advertencia }

/**
 * Componente Toast/Snackbar para mostrar feedback al usuario.
 */
@Composable
fun AppToast(
    message: String,
    tipo: AppToastTipo,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current

    val (bgColor, contentColor, icon) = when (tipo) {
        AppToastTipo.Exito -> Triple(colors.successBg, colors.success, "✅")
        AppToastTipo.Error -> Triple(colors.errorBg, MaterialTheme.colorScheme.error, "⛔")
        AppToastTipo.Advertencia -> Triple(colors.warningBg, colors.warning, "⚠️")
    }

    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = bgColor,
        contentColor = contentColor,
        border = BorderStroke(1.dp, contentColor)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = icon,
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Medium
            )
        }
    }
}

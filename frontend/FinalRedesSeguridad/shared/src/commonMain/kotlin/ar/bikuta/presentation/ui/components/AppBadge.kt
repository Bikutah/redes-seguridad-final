package ar.bikuta.presentation.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ar.bikuta.presentation.ui.theme.LocalAppColors

/**
 * Indicador visual (pill) para marcar el modo actual (Seguro / Inseguro).
 */
@Composable
fun AppBadge(
    texto: String,
    esSeguro: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current

    val bgColor = if (esSeguro) colors.secureBg else colors.insecureBg
    val contentColor = if (esSeguro) colors.secure else colors.insecure
    val borderColor = if (esSeguro) colors.secureBorder else colors.insecureBorder

    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = bgColor,
        contentColor = contentColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .background(color = contentColor, shape = CircleShape)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = texto,
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

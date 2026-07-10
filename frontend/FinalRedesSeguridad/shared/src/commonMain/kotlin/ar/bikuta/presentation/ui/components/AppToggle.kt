package ar.bikuta.presentation.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ar.bikuta.presentation.ui.theme.LocalAppColors

/**
 * Selector de modo (Seguro/Inseguro) con el aspecto visual del HTML (segmented button).
 */
@Composable
fun AppToggle(
    esModoSeguro: Boolean,
    onCambio: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current

    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier.padding(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Botón Inseguro
            val insecureBg = if (!esModoSeguro) colors.insecure else Color.Transparent
            val insecureTextColor = if (!esModoSeguro) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
            
            Text(
                text = "🔓 Inseguro",
                modifier = Modifier
                    .clip(CircleShape)
                    .background(insecureBg)
                    .clickable { onCambio(false) }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                color = insecureTextColor,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )

            // Botón Seguro
            val secureBg = if (esModoSeguro) colors.secure else Color.Transparent
            val secureTextColor = if (esModoSeguro) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant

            Text(
                text = "🔒 Seguro",
                modifier = Modifier
                    .clip(CircleShape)
                    .background(secureBg)
                    .clickable { onCambio(true) }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                color = secureTextColor,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

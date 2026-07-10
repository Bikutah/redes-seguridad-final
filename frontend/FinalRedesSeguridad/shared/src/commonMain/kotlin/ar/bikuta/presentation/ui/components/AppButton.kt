package ar.bikuta.presentation.ui.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import ar.bikuta.presentation.ui.theme.LocalAppColors

enum class AppButtonVariant { Filled, Tonal, Elevated, Outlined, Text, Secondary }

/**
 * Componente Botón centralizado de la app.
 */
@Composable
fun AppButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: AppButtonVariant = AppButtonVariant.Filled,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null,
    isLoading: Boolean = false,
    esInseguro: Boolean = false // Permite cambiar el color si la acción es en modo inseguro
) {
    val colorBase = if (esInseguro) LocalAppColors.current.insecure else MaterialTheme.colorScheme.primary
    val colorOnBase = if (esInseguro) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onPrimary

    val colors = ButtonDefaults.buttonColors(
        containerColor = colorBase,
        contentColor = colorOnBase
    )

    val content: @Composable () -> Unit = {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                color = colorOnBase,
                strokeWidth = 2.dp
            )
            Spacer(modifier = Modifier.width(8.dp))
        } else if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold
        )
    }

    when (variant) {
        AppButtonVariant.Filled -> {
            Button(
                onClick = onClick,
                modifier = modifier,
                enabled = enabled && !isLoading,
                shape = MaterialTheme.shapes.medium,
                colors = colors
            ) { content() }
        }
        AppButtonVariant.Secondary -> {
            OutlinedButton(
                onClick = onClick,
                modifier = modifier,
                enabled = enabled && !isLoading,
                shape = MaterialTheme.shapes.medium,
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.onSurface
                ),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) { content() }
        }
        AppButtonVariant.Elevated -> {
            ElevatedButton(
                onClick = onClick,
                modifier = modifier,
                enabled = enabled && !isLoading,
                shape = MaterialTheme.shapes.medium
            ) { content() }
        }
        AppButtonVariant.Outlined -> {
            OutlinedButton(
                onClick = onClick,
                modifier = modifier,
                enabled = enabled && !isLoading,
                shape = MaterialTheme.shapes.medium
            ) { content() }
        }
        AppButtonVariant.Text -> {
            TextButton(
                onClick = onClick,
                modifier = modifier,
                enabled = enabled && !isLoading,
                shape = MaterialTheme.shapes.medium
            ) { content() }
        }
        AppButtonVariant.Tonal -> {
            // Se asimila a Filled en esta versión, puede customizarse después
            Button(
                onClick = onClick,
                modifier = modifier,
                enabled = enabled && !isLoading,
                shape = MaterialTheme.shapes.medium,
                colors = ButtonDefaults.filledTonalButtonColors()
            ) { content() }
        }
    }
}

package ar.bikuta.presentation.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

enum class AppCardVariant { Filled, Elevated, Outlined }

/**
 * Componente Card centralizado de la app.
 */
@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    variant: AppCardVariant = AppCardVariant.Filled,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val baseModifier = modifier.fillMaxWidth()
    val finalModifier = if (onClick != null) baseModifier.clickable { onClick() } else baseModifier
    
    val cardPadding = Modifier.padding(16.dp)

    when (variant) {
        AppCardVariant.Filled -> {
            Card(
                modifier = finalModifier,
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline) // El diseño HTML tiene border en la card
            ) {
                Column(modifier = cardPadding, content = content)
            }
        }
        AppCardVariant.Elevated -> {
            ElevatedCard(
                modifier = finalModifier,
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.elevatedCardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(modifier = cardPadding, content = content)
            }
        }
        AppCardVariant.Outlined -> {
            OutlinedCard(
                modifier = finalModifier,
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.outlinedCardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = cardPadding, content = content)
            }
        }
    }
}

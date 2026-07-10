package ar.bikuta.presentation.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ar.bikuta.domain.model.ModoConexion

@Composable
fun AppSelectorModo(
    modoActual: ModoConexion,
    onModoCambiado: (ModoConexion) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Inseguro")
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = modoActual == ModoConexion.SEGURO,
            onCheckedChange = { esSeguro ->
                val nuevoModo = if (esSeguro) ModoConexion.SEGURO else ModoConexion.INSEGURO
                onModoCambiado(nuevoModo)
            }
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text("Seguro (HTTPS)")
    }
}

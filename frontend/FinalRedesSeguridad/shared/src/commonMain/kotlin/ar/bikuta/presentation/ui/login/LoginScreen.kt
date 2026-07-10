package ar.bikuta.presentation.ui.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import ar.bikuta.presentation.ui.components.AppBoton
import ar.bikuta.presentation.ui.components.AppCampoTexto
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun LoginScreen(
    viewModel: LoginViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    var usuario by remember { mutableStateOf("") }
    var contrasena by remember { mutableStateOf("") }

    Scaffold { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Iniciar Sesión (Inseguro)",
                style = MaterialTheme.typography.headlineMedium
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            AppCampoTexto(
                valor = usuario,
                onValorCambiado = { usuario = it },
                etiqueta = "Usuario"
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            AppCampoTexto(
                valor = contrasena,
                onValorCambiado = { contrasena = it },
                etiqueta = "Contraseña",
                visualTransformation = PasswordVisualTransformation()
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            if (uiState is LoginUiState.Loading) {
                CircularProgressIndicator()
            } else {
                AppBoton(
                    texto = "Iniciar Sesión",
                    onClick = { viewModel.iniciarSesion(usuario, contrasena) }
                )
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            when (uiState) {
                is LoginUiState.Error -> {
                    Text(
                        text = "Error: ${(uiState as LoginUiState.Error).mensaje}",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
                is LoginUiState.Success -> {
                    val state = uiState as LoginUiState.Success
                    val token = state.sesion.accessToken
                    val perfil = state.perfil
                    
                    Text(
                        text = "Éxito! Token:\n${token.take(20)}...",
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Text(
                        text = "Perfil Obtenido:",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(text = "Nombre: ${perfil.nombre}")
                    Text(text = "Email: ${perfil.email}")
                    Text(text = "Rol: ${perfil.rol}")
                }
                else -> {
                    // Idle o Loading, no mostramos mensaje extra
                }
            }
        }
    }
}

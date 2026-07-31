package ar.bikuta.presentation.ui.login

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import ar.bikuta.domain.model.ModoConexion
import ar.bikuta.presentation.ui.components.AppBadge
import ar.bikuta.presentation.ui.components.AppButton
import ar.bikuta.presentation.ui.components.AppButtonVariant
import ar.bikuta.presentation.ui.components.AppCard
import ar.bikuta.presentation.ui.components.AppErrorMessage
import ar.bikuta.presentation.ui.components.AppTextField
import ar.bikuta.presentation.ui.components.AppToggle
import ar.bikuta.presentation.ui.components.AppTopBar
import ar.bikuta.presentation.ui.theme.LocalAppColors
import ar.bikuta.di.ViewModelProvider

@Composable
fun LoginScreen(
    viewModel: LoginViewModel = remember { ViewModelProvider.getLoginViewModel() }
) {
    val uiState by viewModel.uiState.collectAsState()
    val modoActivo by viewModel.modoActivo.collectAsState()
    
    var usuario by remember { mutableStateOf("") }
    var contrasena by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            AppTopBar(title = "SecureDemo")
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            
            AppToggle(
                esModoSeguro = modoActivo == ModoConexion.SEGURO,
                onCambio = { esSeguro -> 
                    viewModel.cambiarModo(if (esSeguro) ModoConexion.SEGURO else ModoConexion.INSEGURO) 
                },
                modifier = Modifier.padding(bottom = 32.dp)
            )

            // Contenido de Pantalla
            if (uiState is LoginUiState.Success) {
                // Pantalla de Perfil
                val state = uiState as LoginUiState.Success
                val perfil = state.perfil
                val esModoSeguroUsado = state.modoUsado == ModoConexion.SEGURO
                val colors = LocalAppColors.current

                val avatarBg = if (esModoSeguroUsado) colors.secure else colors.insecure
                
                // Avatar Circle
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .background(avatarBg, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = perfil.nombre.take(2).uppercase(),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                AppBadge(
                    texto = "Obtenido en modo ${if (esModoSeguroUsado) "seguro" else "inseguro"}",
                    esSeguro = esModoSeguroUsado
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // M9: Indicador visual de almacenamiento
                val m9Mensaje = if (esModoSeguroUsado) {
                    "Mitigación M9: Token guardado cifrado (Keystore)"
                } else {
                    "Vulnerabilidad M9: Token guardado en texto plano"
                }
                
                Text(
                    text = m9Mensaje,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (esModoSeguroUsado) colors.secure else colors.insecure
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                AppCard {
                    ProfileField("Nombre", perfil.nombre)
                    Spacer(modifier = Modifier.height(12.dp))
                    ProfileField("Username", perfil.username)
                    Spacer(modifier = Modifier.height(12.dp))
                    ProfileField("Email", perfil.email)
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Mostrar de forma visible el rol para la demo M3
                    AppBadge(
                        texto = "ROL: ${perfil.rol.uppercase()}",
                        esSeguro = perfil.rol.lowercase() != "admin" // Si es admin, lo marcamos diferente visualmente
                    )
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                AppCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "TOKEN DE SESIÓN",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = state.sesion.accessToken,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2
                    )
                }
                
                Spacer(modifier = Modifier.weight(1f))
                
                AppButton(
                    text = "Simular Ataque (Inyectar Admin)",
                    onClick = { viewModel.simularAtaque() },
                    variant = AppButtonVariant.Secondary,
                    modifier = Modifier.fillMaxWidth()
                )
                
                Spacer(modifier = Modifier.height(8.dp))

                AppButton(
                    text = "Refrescar perfil",
                    onClick = { viewModel.refrescarPerfil() },
                    variant = AppButtonVariant.Filled,
                    modifier = Modifier.fillMaxWidth()
                )
                
                Spacer(modifier = Modifier.height(8.dp))

                AppButton(
                    text = "Cerrar sesión",
                    onClick = { viewModel.cambiarModo(modoActivo) }, // Resetea el estado forzando a cambiar modo o llamando a logout real
                    variant = AppButtonVariant.Secondary,
                    modifier = Modifier.fillMaxWidth()
                )

            } else {
                // Pantalla de Login
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.Start
                ) {
                    val titulo = if (modoActivo == ModoConexion.SEGURO) "Iniciar Sesión — Modo Seguro" else "Iniciar Sesión — Modo Inseguro"
                    val subtitulo = if (modoActivo == ModoConexion.SEGURO) "Comunicación cifrada de extremo a extremo" else "Modo Inseguro — credenciales sin cifrar"

                    Text(
                        text = titulo,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = subtitulo,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))
                
                AppTextField(
                    valor = usuario,
                    onValorCambiado = { usuario = it },
                    label = "Usuario",
                    modifier = Modifier.fillMaxWidth()
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                AppTextField(
                    valor = contrasena,
                    onValorCambiado = { contrasena = it },
                    label = "Contraseña",
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )
                
                Spacer(modifier = Modifier.height(32.dp))
                
                AppButton(
                    text = "Iniciar Sesión",
                    onClick = { viewModel.iniciarSesion(usuario, contrasena) },
                    isLoading = uiState is LoginUiState.Loading,
                    esInseguro = modoActivo == ModoConexion.INSEGURO,
                    modifier = Modifier.fillMaxWidth()
                )

                if (uiState is LoginUiState.Error) {
                    Spacer(modifier = Modifier.height(32.dp))
                    AppErrorMessage(
                        message = (uiState as LoginUiState.Error).mensaje
                    )
                }
                
                Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
fun ProfileField(label: String, value: String) {
    Column {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Medium
        )
    }
}

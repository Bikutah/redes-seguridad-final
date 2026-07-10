package ar.bikuta

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import ar.bikuta.presentation.ui.login.LoginScreen
import ar.bikuta.presentation.ui.theme.AppTheme
import org.koin.compose.KoinContext

@Composable
@Preview
fun App() {
    AppTheme {
        KoinContext {
            LoginScreen()
        }
    }
}
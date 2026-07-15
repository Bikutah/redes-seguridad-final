package ar.bikuta.di

import ar.bikuta.presentation.ui.login.LoginViewModel
import org.koin.core.component.KoinComponent
import org.koin.core.component.get

object ViewModelProvider : KoinComponent {
    fun getLoginViewModel(): LoginViewModel = get()
}

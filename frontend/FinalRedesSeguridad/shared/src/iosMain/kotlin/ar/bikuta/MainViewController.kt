package ar.bikuta

import androidx.compose.ui.window.ComposeUIViewController
import ar.bikuta.di.initKoin

fun MainViewController() = ComposeUIViewController { App() }

fun doInitKoin() {
    initKoin()
}
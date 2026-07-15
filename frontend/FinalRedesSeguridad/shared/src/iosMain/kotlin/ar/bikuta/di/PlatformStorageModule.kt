package ar.bikuta.di

import com.russhwolf.settings.NSUserDefaultsSettings
import com.russhwolf.settings.Settings
import org.koin.core.module.Module
import org.koin.core.qualifier.named
import org.koin.dsl.module
import platform.Foundation.NSUserDefaults

actual val platformStorageModule: Module = module {
    single<Settings>(named("inseguro")) {
        val userDefaults = NSUserDefaults("sesion_insegura")
        NSUserDefaultsSettings(userDefaults)
    }
    
    single<Settings>(named("seguro")) {
        // En iOS para fines de la demo (enfocada en Android) usamos NSUserDefaults para ambos.
        // En un entorno real, la mitigación segura requeriría integrar Keychain.
        val userDefaults = NSUserDefaults("sesion_segura")
        NSUserDefaultsSettings(userDefaults)
    }
}

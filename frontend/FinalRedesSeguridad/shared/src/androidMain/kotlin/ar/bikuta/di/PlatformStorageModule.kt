package ar.bikuta.di

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.russhwolf.settings.Settings
import com.russhwolf.settings.SharedPreferencesSettings
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.core.qualifier.named
import org.koin.dsl.module

actual val platformStorageModule: Module = module {
    single<Settings>(named("inseguro")) {
        // Almacenamiento en texto plano - Vulnerabilidad M9
        val sharedPrefs = androidContext().getSharedPreferences("sesion_insegura", Context.MODE_PRIVATE)
        SharedPreferencesSettings(sharedPrefs)
    }

    single<Settings>(named("seguro")) {
        // Almacenamiento cifrado con Keystore de Android - Mitigación M9
        val masterKey = MasterKey.Builder(androidContext())
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        
        val sharedPrefs = EncryptedSharedPreferences.create(
            androidContext(),
            "sesion_segura",
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
        SharedPreferencesSettings(sharedPrefs)
    }
}

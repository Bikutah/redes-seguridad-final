package ar.bikuta.di

import ar.bikuta.data.remote.api.AuthApiService
import ar.bikuta.data.remote.api.createSecureHttpClient
import ar.bikuta.data.repository.AuthRepositoryImpl
import ar.bikuta.data.repository.AlmacenamientoTokenInseguroImpl
import ar.bikuta.data.repository.AlmacenamientoTokenSeguroImpl
import ar.bikuta.domain.repository.AlmacenamientoTokenRepository
import ar.bikuta.domain.repository.AuthRepository
import ar.bikuta.domain.usecase.IniciarSesionUseCase
import ar.bikuta.domain.usecase.ObtenerPerfilUseCase
import ar.bikuta.presentation.ui.login.LoginViewModel
import io.ktor.client.HttpClient
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.qualifier.named
import org.koin.dsl.bind
import org.koin.dsl.module
import org.koin.core.module.dsl.viewModelOf
import org.koin.core.module.dsl.viewModel

expect val platformStorageModule: Module

val networkModule = module {
    single(named("inseguro")) {
        HttpClient {
            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true
                    prettyPrint = true
                    isLenient = true
                })
            }
        }
    }
    
    single(named("seguro")) {
        createSecureHttpClient()
    }
    
    single {
        AuthApiService(
            insecureClient = get(named("inseguro")),
            secureClient = get(named("seguro"))
        )
    }
}

val dataModule = module {
    singleOf(::AuthRepositoryImpl) bind AuthRepository::class
    
    single<AlmacenamientoTokenRepository>(named("inseguro")) {
        AlmacenamientoTokenInseguroImpl(get(named("inseguro")))
    }
    
    single<AlmacenamientoTokenRepository>(named("seguro")) {
        AlmacenamientoTokenSeguroImpl(get(named("seguro")))
    }
}

val domainModule = module {
    factoryOf(::IniciarSesionUseCase)
    factoryOf(::ObtenerPerfilUseCase)
}

val presentationModule = module {
    // Usamos factory para ViewModel debido a que inyectamos dependencias cualificadas (named)
    // Compose koinViewModel() puede resolver factories que heredan de ViewModel.
    factory {
        LoginViewModel(
            iniciarSesionUseCase = get(),
            obtenerPerfilUseCase = get(),
            insecureStorage = get(named("inseguro")),
            secureStorage = get(named("seguro"))
        )
    }
}

val sharedModules = listOf(networkModule, platformStorageModule, dataModule, domainModule, presentationModule)

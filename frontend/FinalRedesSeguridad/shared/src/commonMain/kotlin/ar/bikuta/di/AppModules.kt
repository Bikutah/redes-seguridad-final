package ar.bikuta.di

import ar.bikuta.data.remote.api.AuthApiService
import ar.bikuta.data.remote.api.createSecureHttpClient
import ar.bikuta.data.repository.AuthRepositoryImpl
import ar.bikuta.domain.repository.AuthRepository
import ar.bikuta.domain.usecase.IniciarSesionUseCase
import ar.bikuta.domain.usecase.ObtenerPerfilUseCase
import ar.bikuta.presentation.ui.login.LoginViewModel
import io.ktor.client.HttpClient
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.core.qualifier.named
import org.koin.dsl.bind
import org.koin.dsl.module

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
}

val domainModule = module {
    factoryOf(::IniciarSesionUseCase)
    factoryOf(::ObtenerPerfilUseCase)
}

val presentationModule = module {
    viewModelOf(::LoginViewModel)
}

val sharedModules = listOf(networkModule, dataModule, domainModule, presentationModule)

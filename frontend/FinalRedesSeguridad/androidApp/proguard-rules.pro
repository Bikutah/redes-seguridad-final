# Reglas ProGuard/R8 para FinalRedesSeguridad

# 1. kotlinx.serialization
# Requerido para que la des-serialización JSON no crashee en runtime
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keep,allowoptimization class kotlinx.serialization.** { *; }
-keepclassmembers class * {
    @kotlinx.serialization.Serializable *;
}
-keepnames class * {
    @kotlinx.serialization.Serializable *;
}
# Preservar clases generadas por el plugin de serialización
-keep class *$$serializer { *; }

# 2. Ktor
# Ktor usa reflexión internamente para ContentNegotiation y engines
-keep class io.ktor.** { *; }
-keepclassmembers class io.ktor.** { *; }

# 3. Koin
# Koin resuelve dependencias por reflexión
-keep class org.koin.** { *; }

# 4. Modelos de la App
# Las data classes que se envían o reciben por red no deben ofuscarse 
# porque sus nombres de campos deben coincidir con las claves JSON.
-keep class ar.bikuta.data.remote.dto.** { *; }
-keep class ar.bikuta.domain.model.** { *; }

# 5. Compose
-keep class androidx.compose.** { *; }

# 6. ViewModel
-keep class ar.bikuta.presentation.ui.login.LoginViewModel { *; }

# 7. Ignorar advertencias de clases faltantes (Tink / Ktor)
-dontwarn java.lang.management.**
-dontwarn com.google.errorprone.annotations.**

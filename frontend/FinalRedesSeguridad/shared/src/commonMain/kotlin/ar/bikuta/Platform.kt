package ar.bikuta

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
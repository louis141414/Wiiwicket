package io.github.louis141414.wiiwicket

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform

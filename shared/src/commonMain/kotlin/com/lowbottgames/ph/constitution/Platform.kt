package com.lowbottgames.ph.constitution

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform

package com.soiadmahedi.qurantask

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
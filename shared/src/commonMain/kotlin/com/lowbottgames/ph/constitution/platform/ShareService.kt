package com.lowbottgames.ph.constitution.platform

interface ShareService {
    val canShareText: Boolean

    val canShareImages: Boolean

    val systemConfirmsCopy: Boolean
        get() = false

    fun shareText(text: String)

    suspend fun shareImage(png: ByteArray, fileName: String, text: String)
}

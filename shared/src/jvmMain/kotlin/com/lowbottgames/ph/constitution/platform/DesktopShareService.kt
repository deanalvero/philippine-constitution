package com.lowbottgames.ph.constitution.platform

import java.awt.FileDialog
import java.awt.Frame
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class DesktopShareService : ShareService {

    override val canShareText: Boolean = false

    override val canShareImages: Boolean = false

    override fun shareText(text: String) = Unit

    override suspend fun shareImage(png: ByteArray, fileName: String, text: String) {
        val file = chooseFile(fileName) ?: return
        withContext(Dispatchers.IO) { file.writeBytes(png) }
    }

    private fun chooseFile(fileName: String): File? {
        val dialog = FileDialog(null as Frame?, null, FileDialog.SAVE)
        dialog.file = fileName
        dialog.isVisible = true
        return dialog.file?.let { File(dialog.directory, it) }
    }
}

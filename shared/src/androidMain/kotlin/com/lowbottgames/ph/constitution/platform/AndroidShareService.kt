package com.lowbottgames.ph.constitution.platform

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.content.FileProvider
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AndroidShareService(private val context: Context) : ShareService {

    override val canShareText: Boolean = true

    override val canShareImages: Boolean = true

    override val systemConfirmsCopy: Boolean =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

    override fun shareText(text: String) {
        val intent = Intent(Intent.ACTION_SEND)
            .setType("text/plain")
            .putExtra(Intent.EXTRA_TEXT, text)
        context.startActivity(chooser(intent))
    }

    override suspend fun shareImage(png: ByteArray, fileName: String, text: String) {
        val uri = withContext(Dispatchers.IO) {
            val directory = File(context.cacheDir, SHARED_IMAGES_DIRECTORY).apply {
                deleteRecursively()
                mkdirs()
            }
            val file = File(directory, fileName).apply { writeBytes(png) }
            FileProvider.getUriForFile(context, "${context.packageName}.shared-images", file)
        }
        val intent = Intent(Intent.ACTION_SEND)
            .setType("image/png")
            .putExtra(Intent.EXTRA_STREAM, uri)
            .putExtra(Intent.EXTRA_TEXT, text)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            .apply { clipData = ClipData.newRawUri(null, uri) }
        context.startActivity(chooser(intent))
    }

    private fun chooser(intent: Intent): Intent =
        Intent.createChooser(intent, null).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    private companion object {
        const val SHARED_IMAGES_DIRECTORY = "shared_images"
    }
}

@file:OptIn(ExperimentalWasmJsInterop::class)

package com.lowbottgames.ph.constitution.platform

import kotlin.io.encoding.Base64
import kotlin.js.ExperimentalWasmJsInterop
import kotlin.js.js

class BrowserShareService : ShareService {

    override val canShareText: Boolean = supportsTextSharing()

    override val canShareImages: Boolean = supportsImageSharing()

    override fun shareText(text: String) = shareTextWithBrowser(text)

    override suspend fun shareImage(png: ByteArray, fileName: String, text: String) {
        val data = Base64.encode(png)
        if (canShareImages) {
            shareImageWithBrowser(data, fileName, text)
        } else {
            downloadImage(data, fileName)
        }
    }
}

private fun supportsTextSharing(): Boolean = js("typeof navigator.share === 'function'")

private fun supportsImageSharing(): Boolean = js(
    """
    typeof navigator.canShare === 'function' &&
        navigator.canShare({ files: [new File([], 'image.png', { type: 'image/png' })] })
    """,
)

private fun shareTextWithBrowser(text: String): Unit = js(
    "{ navigator.share({ text: text }).catch(function () {}); }",
)

private fun shareImageWithBrowser(data: String, fileName: String, text: String): Unit = js(
    """{
        var bytes = Uint8Array.from(atob(data), function (c) { return c.charCodeAt(0); });
        var file = new File([bytes], fileName, { type: 'image/png' });
        navigator.share({ files: [file], text: text }).catch(function () {});
    }""",
)

private fun downloadImage(data: String, fileName: String): Unit = js(
    """{
        var link = document.createElement('a');
        link.href = 'data:image/png;base64,' + data;
        link.download = fileName;
        link.click();
    }""",
)

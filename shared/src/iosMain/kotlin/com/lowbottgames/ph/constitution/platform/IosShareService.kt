package com.lowbottgames.ph.constitution.platform

import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.useContents
import kotlinx.cinterop.usePinned
import platform.CoreGraphics.CGRectMake
import platform.Foundation.NSData
import platform.Foundation.dataWithBytes
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIImage
import platform.UIKit.popoverPresentationController

class IosShareService : ShareService {

    override val canShareText: Boolean = true

    override val canShareImages: Boolean = true

    override fun shareText(text: String) = share(listOf(text))

    @OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
    override suspend fun shareImage(png: ByteArray, fileName: String, text: String) {
        val data = png.usePinned { bytes ->
            NSData.dataWithBytes(bytes.addressOf(0), png.size.toULong())
        }
        UIImage.imageWithData(data)?.let { image -> share(listOf(image)) }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun share(items: List<Any>) {
        val root = appWindows.firstOrNull { it.isKeyWindow() }?.rootViewController ?: return
        val presenter = generateSequence(root) { it.presentedViewController }.last()
        val controller = UIActivityViewController(items, null)
        controller.popoverPresentationController?.apply {
            sourceView = presenter.view
            sourceRect = presenter.view.bounds.useContents {
                CGRectMake(size.width / 2, size.height / 2, 1.0, 1.0)
            }
        }
        presenter.presentViewController(controller, animated = true, completion = null)
    }
}

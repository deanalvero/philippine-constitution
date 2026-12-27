package com.lowbottgames.ph.constitution.ui.study

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.Clipboard
import androidx.compose.ui.platform.LocalClipboard
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lowbottgames.ph.constitution.data.Annotations
import com.lowbottgames.ph.constitution.data.ContentItem
import com.lowbottgames.ph.constitution.data.HighlightColor
import com.lowbottgames.ph.constitution.data.Passage
import com.lowbottgames.ph.constitution.data.sourceCitation
import com.lowbottgames.ph.constitution.data.toQuote
import com.lowbottgames.ph.constitution.platform.ShareService
import com.lowbottgames.ph.constitution.platform.encodeToPng
import com.lowbottgames.ph.constitution.platform.plainTextClipEntry
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import philippineconstitution.shared.generated.resources.Res
import philippineconstitution.shared.generated.resources.message_copied
import philippineconstitution.shared.generated.resources.message_share_error

enum class SectionAction { Note, Highlight, Copy, Share, Image }

@Composable
fun rememberStudyState(
    viewModel: StudyViewModel,
    shareService: ShareService,
    snackbarHostState: SnackbarHostState,
): StudyState {
    val annotations = viewModel.annotations.collectAsStateWithLifecycle()
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()
    return remember(viewModel, shareService, snackbarHostState, annotations, clipboard, scope) {
        StudyState(viewModel, shareService, snackbarHostState, annotations, clipboard, scope)
    }
}

@Stable
class StudyState(
    private val viewModel: StudyViewModel,
    private val shareService: ShareService,
    private val snackbarHostState: SnackbarHostState,
    annotations: State<Annotations>,
    private val clipboard: Clipboard,
    private val scope: CoroutineScope,
) {
    val annotations: Annotations by annotations

    val dialog: StudyDialog?
        get() = viewModel.dialog

    val canShareText: Boolean
        get() = shareService.canShareText

    val canShareImages: Boolean
        get() = shareService.canShareImages

    fun closeDialog() = viewModel.closeDialog()

    fun toggleBookmark(item: ContentItem.SectionBody) = viewModel.toggleBookmark(item.id)

    fun saveNote(item: ContentItem.SectionBody, text: String) {
        viewModel.saveNote(item.id, text)
        dismissMessage()
        closeDialog()
    }

    fun perform(action: SectionAction, item: ContentItem.SectionBody) {
        when (action) {
            SectionAction.Note -> viewModel.openDialog(StudyDialog.Note(item))
            SectionAction.Highlight -> viewModel.toggleSectionHighlight(item)
            SectionAction.Copy -> copy(item.toQuote())
            SectionAction.Share -> share(item.toQuote())
            SectionAction.Image -> viewModel.openDialog(StudyDialog.Image(item))
        }
    }

    fun highlight(passages: List<Passage>, color: HighlightColor) =
        viewModel.highlight(passages, color)

    fun removeHighlights(passages: List<Passage>) = viewModel.removeHighlights(passages)

    fun copy(passages: List<Passage>) = copy(passages.toQuote(viewModel.sections))

    fun share(passages: List<Passage>) = share(passages.toQuote(viewModel.sections))

    fun shareImage(item: ContentItem.SectionBody, image: ImageBitmap) {
        closeDialog()
        launchSharing {
            shareService.shareImage(
                png = image.encodeToPng(),
                fileName = "${item.id}.png",
                text = item.sourceCitation,
            )
        }
    }

    fun dismissMessage() {
        snackbarHostState.currentSnackbarData?.dismiss()
    }

    private fun copy(text: String) {
        scope.launch {
            clipboard.setClipEntry(plainTextClipEntry(text))
            if (!shareService.systemConfirmsCopy) {
                snackbarHostState.showSnackbar(getString(Res.string.message_copied))
            }
        }
    }

    private fun share(text: String) = launchSharing { shareService.shareText(text) }

    private fun launchSharing(share: suspend () -> Unit) {
        scope.launch {
            try {
                share()
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                snackbarHostState.showSnackbar(getString(Res.string.message_share_error))
            }
        }
    }
}

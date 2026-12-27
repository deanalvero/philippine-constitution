package com.lowbottgames.ph.constitution.ui.study

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.lowbottgames.ph.constitution.data.ContentItem
import com.lowbottgames.ph.constitution.data.ReadingPreferences
import com.lowbottgames.ph.constitution.ui.components.ConfirmationDialog
import com.lowbottgames.ph.constitution.ui.theme.fontFamily
import org.jetbrains.compose.resources.stringResource
import philippineconstitution.shared.generated.resources.Res
import philippineconstitution.shared.generated.resources.action_cancel
import philippineconstitution.shared.generated.resources.action_delete
import philippineconstitution.shared.generated.resources.action_save
import philippineconstitution.shared.generated.resources.note_discard
import philippineconstitution.shared.generated.resources.note_discard_title
import philippineconstitution.shared.generated.resources.note_hint
import philippineconstitution.shared.generated.resources.note_keep_editing
import philippineconstitution.shared.generated.resources.section_save_image
import philippineconstitution.shared.generated.resources.section_share_image

@Composable
fun StudyDialogs(state: StudyState, preferences: ReadingPreferences) {
    when (val dialog = state.dialog) {
        null -> Unit
        is StudyDialog.Note -> NoteDialog(
            title = dialog.item.citation,
            note = state.annotations.notes[dialog.item.id].orEmpty(),
            onSave = { state.saveNote(dialog.item, it) },
            onDismiss = state::closeDialog,
        )
        is StudyDialog.Image -> SectionImageDialog(
            item = dialog.item,
            fontFamily = preferences.font.fontFamily,
            canShare = state.canShareImages,
            onShare = { state.shareImage(dialog.item, it) },
            onDismiss = state::closeDialog,
        )
    }
}

@Composable
private fun NoteDialog(
    title: String,
    note: String,
    onSave: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val text = rememberTextFieldState(note)
    val focusRequester = remember { FocusRequester() }
    var isConfirmingDiscard by rememberSaveable { mutableStateOf(false) }
    val dismiss = {
        if (text.text.trim().toString() == note) onDismiss() else isConfirmingDiscard = true
    }

    LaunchedEffect(focusRequester) { focusRequester.requestFocus() }

    AlertDialog(
        onDismissRequest = dismiss,
        title = { Text(title) },
        text = {
            OutlinedTextField(
                state = text,
                modifier = Modifier.fillMaxWidth().focusRequester(focusRequester),
                label = { Text(stringResource(Res.string.note_hint)) },
                lineLimits = TextFieldLineLimits.MultiLine(minHeightInLines = 4, maxHeightInLines = 10),
            )
        },
        confirmButton = {
            TextButton(onClick = { onSave(text.text.toString()) }) {
                Text(stringResource(Res.string.action_save))
            }
        },
        dismissButton = {
            Row {
                if (note.isNotEmpty()) {
                    TextButton(onClick = { onSave("") }) {
                        Text(stringResource(Res.string.action_delete))
                    }
                }
                TextButton(onClick = dismiss) { Text(stringResource(Res.string.action_cancel)) }
            }
        },
    )

    if (isConfirmingDiscard) {
        ConfirmationDialog(
            title = stringResource(Res.string.note_discard_title),
            confirmLabel = stringResource(Res.string.note_discard),
            dismissLabel = stringResource(Res.string.note_keep_editing),
            onConfirm = onDismiss,
            onDismiss = { isConfirmingDiscard = false },
        )
    }
}

@Composable
private fun SectionImageDialog(
    item: ContentItem.SectionBody,
    fontFamily: FontFamily,
    canShare: Boolean,
    onShare: (ImageBitmap) -> Unit,
    onDismiss: () -> Unit,
) {
    val textMeasurer = rememberTextMeasurer()
    val colors = MaterialTheme.colorScheme
    val image = remember(item, textMeasurer, colors, fontFamily) {
        createSectionImage(item, textMeasurer, colors, fontFamily)
    }
    val label = stringResource(
        if (canShare) Res.string.section_share_image else Res.string.section_save_image,
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(label) },
        text = {
            Image(
                bitmap = image,
                contentDescription = item.citation,
                modifier = Modifier.fillMaxWidth().heightIn(max = 480.dp),
            )
        },
        confirmButton = { TextButton(onClick = { onShare(image) }) { Text(label) } },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(Res.string.action_cancel)) }
        },
    )
}

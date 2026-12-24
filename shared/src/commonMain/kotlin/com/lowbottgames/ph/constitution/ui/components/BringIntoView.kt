package com.lowbottgames.ph.constitution.ui.components

import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier

@Composable
fun Modifier.bringIntoViewOnce(onFinished: () -> Unit = {}): Modifier {
    val requester = remember { BringIntoViewRequester() }
    LaunchedEffect(requester) {
        requester.bringIntoView()
        onFinished()
    }
    return bringIntoViewRequester(requester)
}

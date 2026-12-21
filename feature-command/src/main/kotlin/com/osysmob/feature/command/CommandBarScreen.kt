package com.osysmob.feature.command

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewFontScale
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.osysmob.core.design.OSysMobTheme
import com.osysmob.core.design.Tokens
import com.osysmob.core.design.verticalSwipe

/**
 * Opens with a swipe down from the home screen and closes with a swipe up or Back. For now it only says what is
 * coming; the commands themselves follow in a later update.
 */
@Composable
fun CommandBarScreen(onClose: () -> Unit, modifier: Modifier = Modifier) {
    BackHandler(onBack = onClose)

    Surface(modifier = modifier.fillMaxSize(), color = Tokens.color.background) {
        Column(
            modifier =
                Modifier
                    .safeDrawingPadding()
                    .verticalSwipe(onSwipeUp = onClose)
                    .padding(Tokens.spacing.m),
            verticalArrangement = Arrangement.spacedBy(Tokens.spacing.m)
        ) {
            // Where the command field will be, at the top where the swipe started.
            Surface(
                modifier = Modifier.fillMaxWidth().heightIn(min = Tokens.size.touchTarget),
                shape = Tokens.shape.control,
                color = Tokens.color.card
            ) {
                Text(
                    text = stringResource(R.string.command_hint),
                    modifier = Modifier.padding(horizontal = Tokens.spacing.l, vertical = Tokens.spacing.m),
                    color = Tokens.color.mutedText,
                    style = Tokens.type.body
                )
            }
            Text(
                text = stringResource(R.string.command_coming),
                modifier = Modifier.padding(horizontal = Tokens.spacing.s),
                style = Tokens.type.body
            )
            TextButton(
                onClick = onClose,
                modifier = Modifier.heightIn(min = Tokens.size.touchTarget),
                shape = Tokens.shape.control
            ) {
                Text(stringResource(R.string.command_close))
            }
        }
    }
}

@PreviewLightDark
@PreviewFontScale
@Composable
private fun CommandBarPreview() {
    OSysMobTheme {
        CommandBarScreen(onClose = {})
    }
}

// SPDX-License-Identifier: GPL-3.0-or-later
package com.curiouspace.orbit_launcher.ui.home

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.curiouspace.orbit_launcher.R
import com.curiouspace.orbit_launcher.data.replyText
import com.curiouspace.orbit_launcher.media.NotificationCountBus
import com.curiouspace.orbit_launcher.media.NotificationLine

/**
 * No Send button: it would sit at the right edge, under the strip that opens the app list, and a tap
 * there opens the list instead. The keyboard's own Send key does it.
 *
 * A one-line reply box under a notification line. Drawn in the home screen's own text colour and
 * merged into the ambient style, so it follows the theme font like the line above it. The typed
 * text lives only in this composable and goes straight to the app's own reply action.
 */
@Composable
fun NotificationReplyField(
    line: NotificationLine,
    contentColor: Color,
    textSp: Int,
    onDone: () -> Unit,
) {
    val context = LocalContext.current
    var text by remember { mutableStateOf("") }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { focus.requestFocus() } }
    val send = {
        val typed = replyText(text)
        if (typed != null) {
            if (NotificationCountBus.reply(context, line, typed)) {
                onDone()
            } else {
                Toast.makeText(context, R.string.notification_reply_failed, Toast.LENGTH_SHORT).show()
            }
        }
    }
    Row(
        Modifier.fillMaxWidth().padding(top = 2.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        val style = LocalTextStyle.current.merge(androidx.compose.ui.text.TextStyle(color = contentColor, fontSize = textSp.sp))
        BasicTextField(
            value = text,
            onValueChange = { text = it },
            textStyle = style,
            cursorBrush = SolidColor(contentColor),
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
            keyboardActions = KeyboardActions(onSend = { send() }),
            modifier = Modifier.fillMaxWidth().focusRequester(focus),
            decorationBox = { inner ->
                if (text.isEmpty()) {
                    Text(stringResource(R.string.notification_reply_hint), style = style, color = contentColor.copy(alpha = 0.5f))
                }
                inner()
            },
        )
    }
}

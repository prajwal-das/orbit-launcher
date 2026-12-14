// SPDX-License-Identifier: GPL-3.0-or-later
package com.curiouspace.orbit_launcher.ui.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.curiouspace.orbit_launcher.OrbitApp
import com.curiouspace.orbit_launcher.R
import kotlinx.coroutines.launch

/** Reply from the home screen's notification lines. Reads and writes the prefs itself, like the clock settings. */
@Composable
fun NotificationReplySettings() {
    val prefs = (LocalContext.current.applicationContext as OrbitApp).prefs
    val on by prefs.notificationReply.collectAsState(initial = true)
    val scope = rememberCoroutineScope()
    SwitchRowWithDetail(
        label = stringResource(R.string.settings_notification_reply),
        detail = stringResource(R.string.settings_notification_reply_detail),
        checked = on,
        onCheckedChange = { scope.launch { prefs.setNotificationReply(it) } },
    )
}

// SPDX-License-Identifier: GPL-3.0-or-later
package com.curiouspace.orbit_launcher.media

import android.app.ActivityOptions
import android.app.PendingIntent
import android.app.RemoteInput
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Build
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** One notification as the home screen shows it: a line of text, and where tapping it goes. */
data class NotificationLine(
    val key: String,
    val text: String,
    val intent: PendingIntent?,
    /** Whether the notification asked to go away once opened, as tapping it in the shade would. */
    val autoCancel: Boolean,
    /** The conversation it belongs to, as [conversationKey], or null for any other kind. */
    val conversation: String? = null,
    /** When it was posted, to put several apps' lines in one order. */
    val postTime: Long = 0L,
    /** How to answer it from the home screen, for a messaging notification that allows it. */
    val reply: ReplyTarget? = null,
)

/** The action that sends a reply and the text box it fills. Held in memory with the line, never saved. */
data class ReplyTarget(val action: PendingIntent, val input: RemoteInput, val allInputs: List<RemoteInput>)

/** A conversation's shortcut as the bus keys it, the same for a notification and a pinned chat. */
fun conversationKey(packageName: String, shortcutId: String) = "$packageName/$shortcutId"

/** How many of an app's notifications the home screen lists under it, newest first. */
const val MAX_NOTIFICATION_LINES = 3

/**
 * How many notifications each package is currently showing.
 *
 * Bridges the NotificationListenerService to the UI for the same reason [NowPlayingBus] does:
 * the system owns the service and hands the app no handle to it.
 *
 * Also the newest notifications' text per package, for the home screen to show only when
 * asked to: it puts whatever arrived in front of whoever is looking at the phone, so the
 * setting is off unless someone turns it on. Held in memory and never written anywhere.
 */
object NotificationCountBus {
    private val _counts = MutableStateFlow<Map<String, Int>>(emptyMap())
    val counts: StateFlow<Map<String, Int>> = _counts

    /** Every previewable line per package, newest first; trimmed where it is shown. */
    private val _previews = MutableStateFlow<Map<String, List<NotificationLine>>>(emptyMap())
    val previews: StateFlow<Map<String, List<NotificationLine>>> = _previews

    /** How many notifications each conversation is showing, by [conversationKey]. */
    private val _conversationCounts = MutableStateFlow<Map<String, Int>>(emptyMap())
    val conversationCounts: StateFlow<Map<String, Int>> = _conversationCounts

    /**
     * The chats pinned on the home screen, by [conversationKey]. Their notifications are shown
     * on the chat itself and left off the app's own row and badge (#181).
     */
    val pinnedConversations = MutableStateFlow<Set<String>>(emptySet())

    /** Set by the service while it is connected, since only it can dismiss a notification. */
    var canceller: ((String) -> Unit)? = null

    fun update(
        counts: Map<String, Int>,
        previews: Map<String, List<NotificationLine>>,
        conversationCounts: Map<String, Int> = emptyMap(),
    ) {
        _counts.value = counts
        _previews.value = previews
        _conversationCounts.value = conversationCounts
    }

    /** Clears the notification, as swiping it away in the shade would. */
    fun dismiss(key: String) {
        runCatching { canceller?.invoke(key) }
    }

    /** Opens what the notification opens, as the shade would. False if there was nothing to open. */
    fun open(context: Context, line: NotificationLine): Boolean {
        val intent = line.intent ?: return false
        val sent = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                val options = ActivityOptions.makeBasic()
                    .setPendingIntentBackgroundActivityStartMode(ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED)
                intent.send(context, 0, null, null, null, null, options.toBundle())
            } else {
                intent.send()
            }
        }.isSuccess
        if (sent && line.autoCancel) runCatching { canceller?.invoke(line.key) }
        return sent
    }

    /**
     * Sends [text] through the notification's own reply action, as typing into the shade would.
     * False if the app has dropped the action since (a PendingIntent is cancelled when it does).
     */
    fun reply(context: Context, line: NotificationLine, text: String): Boolean {
        val target = line.reply ?: return false
        val results = Bundle().apply { putCharSequence(target.input.resultKey, text) }
        val fill = Intent()
        RemoteInput.addResultsToIntent(target.allInputs.toTypedArray(), fill, results)
        return runCatching { target.action.send(context, 0, fill) }.isSuccess
    }

    /** Nothing is known once the service goes, and a stale badge is worse than no badge. */
    fun clear() {
        _counts.value = emptyMap()
        _previews.value = emptyMap()
        _conversationCounts.value = emptyMap()
    }
}

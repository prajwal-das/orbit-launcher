// SPDX-License-Identifier: GPL-3.0-or-later
package com.curiouspace.orbit_launcher.data

/** The bits of a notification action that decide whether it is the one to reply with. */
data class ReplyCandidate(
    /** `Notification.Action.getSemanticAction()`, or 0 where the platform predates it. */
    val semantic: Int,
    /** Whether one of its remote inputs takes typed text, rather than only choices. */
    val freeForm: Boolean,
)

const val SEMANTIC_ACTION_REPLY = 1

/**
 * Which action to reply with, as an index into [actions], or null when none can take typed text.
 *
 * An app marks its reply action with the reply semantic, and that is the one to trust: a
 * messaging notification can carry other actions with a text box too ("Add note", "Snooze
 * until…"), and typing a message into one of those is worse than offering no reply at all.
 * Apps that never set the semantic are served by taking the first action that accepts text.
 */
fun chooseReplyAction(actions: List<ReplyCandidate>): Int? {
    val typed = actions.withIndex().filter { it.value.freeForm }
    return (typed.firstOrNull { it.value.semantic == SEMANTIC_ACTION_REPLY } ?: typed.firstOrNull())?.index
}

/**
 * Keeps one item per conversation, the first, for a list already newest-first. Two notifications
 * of one chat would otherwise offer two reply boxes for the same thread, one of them answering a
 * message that is no longer the latest. Items without a conversation are all kept.
 */
fun <T> collapseConversations(newestFirst: List<T>, conversationOf: (T) -> String?): List<T> {
    val seen = HashSet<String>()
    return newestFirst.filter { item ->
        val c = conversationOf(item)
        c == null || seen.add(c)
    }
}

/** A reply is sent as typed, minus surrounding blanks; nothing at all is not a reply. */
fun replyText(typed: String): String? = typed.trim().takeIf { it.isNotEmpty() }

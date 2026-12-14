// SPDX-License-Identifier: GPL-3.0-or-later
package com.curiouspace.orbit_launcher.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NotificationReplyTest {
    @Test fun prefersTheReplySemanticOverAnEarlierTextAction() {
        val actions = listOf(ReplyCandidate(0, true), ReplyCandidate(SEMANTIC_ACTION_REPLY, true))
        assertEquals(1, chooseReplyAction(actions))
    }

    @Test fun fallsBackToFirstTextActionWithoutSemantic() {
        assertEquals(1, chooseReplyAction(listOf(ReplyCandidate(0, false), ReplyCandidate(0, true), ReplyCandidate(0, true))))
    }

    @Test fun choicesOnlyIsNotAReply() {
        assertNull(chooseReplyAction(listOf(ReplyCandidate(SEMANTIC_ACTION_REPLY, false))))
        assertNull(chooseReplyAction(emptyList()))
    }

    @Test fun keepsNewestPerConversationAndAllUnthreaded() {
        val items = listOf("a1" to "A", "b1" to "B", "a0" to "A", "x" to null, "y" to null)
        assertEquals(listOf("a1", "b1", "x", "y"), collapseConversations(items) { it.second }.map { it.first })
    }

    @Test fun blankReplyIsNothing() {
        assertNull(replyText("  \n"))
        assertEquals("hi there", replyText("  hi there "))
    }
}

package com.sami.assistant

import com.sami.assistant.ai.LocalCommandRouter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalCommandRouterTest {
    @Test fun exactWakeWordRespondsInBengali() {
        val res = LocalCommandRouter.route("সামি")
        assertTrue(res is LocalCommandRouter.LocalMatch.DirectReply)
        assertEquals("জি, বলুন। আমি শুনছি।", (res as LocalCommandRouter.LocalMatch.DirectReply).text)
    }

    @Test fun offlineNoteCreatesPlan() {
        val res = LocalCommandRouter.route("নোট রাখো বিকেলে বাজার করতে হবে")
        assertTrue(res is LocalCommandRouter.LocalMatch.Plan)
    }
}

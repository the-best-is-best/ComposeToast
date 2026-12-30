package org.github.tbib.compose_toast.toast_ui

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TestTimeSource

class ToastMailboxTest {
    @Test
    fun latestMessageWinsAndOldDismissCannotClearIt() {
        val mailbox = ToastMailbox(TestTimeSource())
        mailbox.publish("first", NativeToastTypeCMP.SHORT)
        val first = checkNotNull(mailbox.pending.value)
        mailbox.publish("second", NativeToastTypeCMP.LONG)
        val latest = checkNotNull(mailbox.pending.value)
        mailbox.dismiss(first)
        assertSame(latest, mailbox.pending.value)
        assertEquals("second", latest.message)
        assertEquals(3500L, latest.durationMillis)
        mailbox.dismiss(latest)
        assertNull(mailbox.pending.value)
    }

    @Test
    fun pendingRequestHasBoundedLifetime() {
        val clock = TestTimeSource()
        val mailbox = ToastMailbox(clock)
        mailbox.publish("short", NativeToastTypeCMP.SHORT)
        val request = checkNotNull(mailbox.pending.value)
        clock += 1500.milliseconds
        assertEquals(500L, request.remainingMillis())
        clock += 1000.milliseconds
        assertEquals(0L, request.remainingMillis())
    }
}

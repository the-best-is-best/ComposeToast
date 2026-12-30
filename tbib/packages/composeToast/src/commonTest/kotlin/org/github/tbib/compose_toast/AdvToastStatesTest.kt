package org.github.tbib.compose_toast

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class AdvToastStatesTest {
    @Test
    fun olderTimerCannotHideNewerToast() = runTest {
        val state = AdvToastStates()
        launch { state.show("first", 100) }
        runCurrent()
        advanceTimeBy(50)
        launch { state.show("second", 200) }
        runCurrent()
        advanceTimeBy(50)
        runCurrent()
        assertTrue(state.show)
        assertEquals("second", state.message)
        advanceTimeBy(150)
        runCurrent()
        assertFalse(state.show)
    }

    @Test
    fun oldTimerCannotDismissToastShownAfterExplicitDismissal() = runTest {
        val state = AdvToastStates()
        launch { state.show("first", 100) }
        runCurrent()
        state.dismiss()
        assertFalse(state.show)
        launch { state.show("next", 200) }
        runCurrent()
        advanceTimeBy(100)
        runCurrent()
        assertTrue(state.show)
        assertEquals("next", state.message)
    }
}

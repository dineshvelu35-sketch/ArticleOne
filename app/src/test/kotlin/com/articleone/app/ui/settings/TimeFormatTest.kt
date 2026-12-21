package com.articleone.app.ui.settings

import org.junit.Assert.assertEquals
import org.junit.Test

class TimeFormatTest {
    @Test
    fun `reminder time is shown on a 12-hour clock`() {
        assertEquals("12:00 AM", formatTime12h(0, 0))
        assertEquals("7:05 AM", formatTime12h(7, 5))
        assertEquals("12:30 PM", formatTime12h(12, 30))
        assertEquals("7:00 PM", formatTime12h(19, 0))
        assertEquals("11:59 PM", formatTime12h(23, 59))
    }
}

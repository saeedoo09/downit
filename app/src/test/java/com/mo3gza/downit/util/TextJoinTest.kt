package com.mo3gza.downit.util

import org.junit.Assert.assertEquals
import org.junit.Test

class TextJoinTest {
    @Test
    fun joinsLikeJoinToString() {        assertEquals(
            connectWithDelimiter("123", "456", "789", delimiter = ","),
            listOf(123, 456, 789).joinToString(separator = ",") { it.toString() },
        )
        assertEquals(connectWithDelimiter(delimiter = ","), "")
        assertEquals(emptyList<String>().joinToString(separator = ",") { it }, "")
    }
}

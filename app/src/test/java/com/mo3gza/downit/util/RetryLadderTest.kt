package com.mo3gza.downit.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RetryLadderTest {
    private val withToken = { client: String ->
        YoutubePoToken.extractorArgs("abc", playerClient = client)!!
    }

    @Test
    fun pickedQualityIsNeverReplaced() {
        for (attempt in 1..RetryLadder.MAX_RETRIES) {
            val keys = RetryLadder.options(attempt, picked = true, audioOnly = false).map { it.first }
            assertFalse("attempt $attempt changed -f", "-f" in keys)
        }
    }

    @Test
    fun withoutAPickTheFormatLoosens() {
        assertEquals(listOf("-f" to "bv*+ba/b"), RetryLadder.options(3, picked = false, audioOnly = false))
        assertTrue(("-f" to "ba/b") in RetryLadder.options(4, picked = false, audioOnly = true))
    }

    @Test
    fun poTokenRidesAlongWithEveryClientSwitch() {
        for (attempt in 2..RetryLadder.MAX_RETRIES) {
            RetryLadder.options(attempt, picked = true, audioOnly = false, youtubeArgs = withToken)
                .filter { it.first == "--extractor-args" }
                .forEach { (_, value) ->
                    assertTrue(value!!.startsWith("youtube:player_client="))
                    assertTrue("token lost on attempt $attempt", "po_token=web.gvs+abc" in value)
                }
        }
    }

    @Test
    fun clientAndTokenShareOneValue() {
        assertEquals(
            "youtube:player_client=ios,tv;po_token=web.gvs+abc;skip=translated_subs",
            YoutubePoToken.extractorArgs("abc", skipTranslatedSubs = true, playerClient = "ios,tv"),
        )
    }
}

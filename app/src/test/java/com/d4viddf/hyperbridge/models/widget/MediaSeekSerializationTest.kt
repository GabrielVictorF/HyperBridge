package com.d4viddf.hyperbridge.models.widget

import kotlinx.serialization.json.Json
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MediaSeekSerializationTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test fun existingProgressDoesNotSeekByDefault() {
        val node = json.decodeFromString(ProgressNode.serializer(), """{"id":"legacy"}""")
        assertFalse(node.seekEnabled)
    }

    @Test fun optInSurvivesRoundTrip() {
        val node = ProgressNode(id = "media", valueTemplate = "{media.progress}", seekEnabled = true)
        val decoded = json.decodeFromString(
            ProgressNode.serializer(), json.encodeToString(ProgressNode.serializer(), node)
        )
        assertTrue(decoded.seekEnabled)
    }
}

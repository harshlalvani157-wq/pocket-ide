package com.jarves.mh.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppLoggerTest {
    @Test
    fun redactsSecretsUrlsAndEmailAddresses() {
        val result = AppLogger.redact(
            "Bearer abc123 api_key=secret access_token:token https://example.com/a?code=oauth " +
                "user@example.com",
        )
        assertFalse(result.contains("abc123"))
        assertFalse(result.contains("secret"))
        assertFalse(result.contains("token"))
        assertFalse(result.contains("https://example.com"))
        assertFalse(result.contains("user@example.com"))
        assertTrue(result.contains("[redacted]"))
        assertTrue(result.contains("[url-redacted]"))
        assertTrue(result.contains("[email-redacted]"))
    }

    @Test
    fun formattedLinesHaveLevelCategoryAndBoundedMessage() {
        val line = AppLogger.formatLine("time", "E", "runtime", "x".repeat(3_000))
        assertTrue(line.startsWith("[time] ["))
        assertTrue(line.contains("] [E] [runtime] "))
        assertTrue(line.endsWith("\n"))
        assertTrue(line.length <= 2_050)
    }
}

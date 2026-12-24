package com.mqttsnet.thinglinks.feature.me.about

import kotlin.test.Test
import kotlin.test.assertEquals

class LicenseBookTest {
    private val license = License("示例组件", "1.0.0", "MIT", "https://example.com")

    /** 只接起折开的行，文字一个都不能少 */
    @Test
    fun joinsWrappedLines() {
        val book = LicenseBook(listOf(license), mapOf("MIT" to "  Example License\n      Version 1\n\n\n   1. First line\n      goes on.\n\n"))
        assertEquals(listOf("Example License Version 1", "1. First line goes on."), book.paragraphs(license))
        assertEquals(emptyList(), book.paragraphs(license.copy(license = "BSD-3-Clause")))
    }
}

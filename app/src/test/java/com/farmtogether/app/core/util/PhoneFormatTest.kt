package com.farmtogether.app.core.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PhoneFormatTest
{
    @Test
    fun `every way of writing a number gives the same result`()
    {
        listOf("012 345 678", "12345678", "85512345678", "+855 12 345 678", "(012) 345-678").forEach {
            assertEquals(it, "+85512345678", normalizePhone(it))
        }
        assertEquals("+855961234567", normalizePhone("096 123 4567"))
    }

    @Test
    fun `numbers that are not Cambodian are refused`()
    {
        listOf("", "12345", "+1 202 555 0123", "0012345678", "phone").forEach { assertNull(it, normalizePhone(it)) }
    }
}

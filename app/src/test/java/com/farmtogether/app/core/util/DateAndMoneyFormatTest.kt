package com.farmtogether.app.core.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DateAndMoneyFormatTest
{
    @Test
    fun `a month knows its first and last day`()
    {
        assertEquals("2028-02-01" to "2028-02-29", Month(2028, 2).let { it.firstDay to it.lastDay })
        assertEquals("2026-12-31", Month(2026, 12).lastDay)
    }

    @Test
    fun `months continue across years`()
    {
        assertEquals(Month(2027, 1), Month(2026, 12).plus(1))
        assertEquals(Month(2025, 12), Month(2026, 1).plus(-1))
        assertTrue(Month(2026, 12) < Month(2027, 1))
    }

    @Test
    fun `dates survive the date picker`()
    {
        assertEquals("2026-12-25", utcMillisToDate(dateToUtcMillis("2026-12-25")))
        assertEquals("25 December 2026", formatDate("2026-12-25").en)
    }

    @Test
    fun `reads amounts with or without separators`()
    {
        assertEquals(10_000.0, parseAmount("10,000"))
        assertEquals(1_250_000.0, parseAmount(" 1250000 "))
        assertEquals(12.5, parseAmount("12.50"))
        listOf("", "0", "-5", "1,00", "2,5", "12.345", "abc", "9999999999999").forEach { assertNull(it, parseAmount(it)) }
    }

    @Test
    fun `shows amounts`()
    {
        assertEquals("៛1,350,000", formatMoney(1_350_000.0, "៛"))
        assertEquals("−$12.50", formatMoney(-12.5, "$"))
        assertEquals("150000000", amountToInput(150_000_000.0))
    }
}

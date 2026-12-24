package com.farmtogether.app.core.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AreaFormatTest
{
    @Test
    fun `accepts a point or a comma as the decimal separator`()
    {
        assertEquals(2.5, parseArea(" 2.5 ")!!, 0.0)
        assertEquals(2.5, parseArea("2,5")!!, 0.0)
        assertEquals(99_999_999.99, parseArea("99999999.99")!!, 0.0)
    }

    @Test
    fun `refuses what the backend cannot store or could misread`()
    {
        listOf("", "0", "0.00", "-1", "1.234", "1,000", "100000000", "two").forEach { assertNull(it, parseArea(it)) }
    }

    @Test
    fun `formats without needless zeros or exponents`()
    {
        assertEquals("2.5", formatArea(2.5))
        assertEquals("3", formatArea(3.0))
        assertEquals("20000000", formatArea(20_000_000.0))
    }
}

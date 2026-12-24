package com.farmtogether.app.feature.farm.presentation.home

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DayTimeTest
{
    @Test
    fun `the greeting follows the time of day`()
    {
        assertEquals("Good evening", greetingAt(3).en)
        assertEquals("Good morning", greetingAt(4).en)
        assertEquals("Good morning", greetingAt(11).en)
        assertEquals("Good afternoon", greetingAt(12).en)
        assertEquals("Good evening", greetingAt(17).en)
    }

    @Test
    fun `the sun is highest at noon and never below the ground`()
    {
        val day = (0..23).map(::sunHeightAt)
        assertEquals(12, day.indices.maxBy { day[it] })
        assertTrue(day.all { it in 0f..1f })
        assertEquals(0f, day[0], 0f)
    }
}

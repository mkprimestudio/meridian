package app.meridian

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ZonesTest {

    private fun city(name: String, zone: String) = Zones.City(name, zone)
    private val fixed = 1_767_225_600_000L // 2026-01-01T00:00:00Z

    @Test
    fun presetsAreDistinctZones() {
        val presets = Zones.presets()
        assertTrue(presets.size >= 10)
        assertEquals(presets.size, presets.map { it.zoneId }.toSet().size)
    }

    @Test
    fun gridHasTwentyFourSlots() {
        val slots = Zones.grid(listOf(city("Cairo", "Africa/Cairo")), Zones.dayStart("Africa/Cairo", fixed))
        assertEquals(24, slots.size)
        assertEquals(0, slots[0].referenceHour)
    }

    @Test
    fun eachCityGetsItsOwnLocalHour() {
        val cities = listOf(city("Cairo", "Africa/Cairo"), city("Tokyo", "Asia/Tokyo"), city("New York", "America/New_York"))
        val slots = Zones.grid(cities, Zones.dayStart("Africa/Cairo", fixed))
        val noon = slots[12]
        assertEquals(3, noon.hours.size)
        // Tokyo is ahead of Cairo, New York is behind
        assertTrue(noon.hours[1] != noon.hours[0])
        assertTrue(noon.hours[2] != noon.hours[0])
    }

    @Test
    fun awakeCountsWorkingHours() {
        val cities = listOf(city("Cairo", "Africa/Cairo"), city("London", "Europe/London"))
        val slots = Zones.grid(cities, Zones.dayStart("Africa/Cairo", fixed))
        slots.forEach { slot ->
            val expected = slot.hours.count { it in Zones.WORK_START until Zones.WORK_END }
            assertEquals(expected, slot.awake)
        }
    }

    @Test
    fun fullOverlapIsFoundWhenItExists() {
        val cities = listOf(city("Cairo", "Africa/Cairo"), city("Berlin", "Europe/Berlin"))
        val slots = Zones.grid(cities, Zones.dayStart("Africa/Cairo", fixed))
        val windows = Zones.fullOverlaps(slots)
        assertTrue(windows.isNotEmpty())
        assertTrue(windows.all { it[1] > it[0] })
    }

    @Test
    fun distantCitiesFallBackToTheBestPartialWindow() {
        val cities = listOf(city("Cairo", "Africa/Cairo"), city("San Francisco", "America/Los_Angeles"))
        val slots = Zones.grid(cities, Zones.dayStart("Africa/Cairo", fixed))
        val best = Zones.bestPartial(slots)
        assertTrue(best.isNotEmpty())
        val most = slots.maxOf { it.awake }
        assertTrue(most >= 1)
    }

    @Test
    fun hourLabelsWrapAround() {
        assertEquals("12am", Zones.hourLabel(0))
        assertEquals("12pm", Zones.hourLabel(12))
        assertEquals("1pm", Zones.hourLabel(13))
        assertEquals("11pm", Zones.hourLabel(23))
        assertEquals("12am", Zones.hourLabel(24))
    }

    @Test
    fun rangeLabelReadsAsATime() {
        assertEquals("3pm–5pm", Zones.rangeLabel(intArrayOf(15, 17)))
    }
}

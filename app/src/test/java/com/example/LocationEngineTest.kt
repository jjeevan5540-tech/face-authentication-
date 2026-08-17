package com.example

import com.example.location.LocationEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LocationEngineTest {

    @Test
    fun `haversine distance between same coordinates is zero`() {
        val lat = 12.9716
        val lon = 77.5946
        val dist = LocationEngine.calculateHaversineDistanceMeters(lat, lon, lat, lon)
        assertEquals(0.0f, dist, 0.01f)
    }

    @Test
    fun `haversine distance calculates accurate office perimeter distance`() {
        // Offset latitude by ~0.0003 deg (~33 meters)
        val lat1 = 12.9716
        val lon1 = 77.5946
        val lat2 = 12.9719
        val lon2 = 77.5946

        val dist = LocationEngine.calculateHaversineDistanceMeters(lat1, lon1, lat2, lon2)
        assertTrue("Distance should be approximately 33 meters (actual: $dist)", dist in 30.0f..36.0f)
    }

    @Test
    fun `route deviation detects excessive speed above 15 km per hour`() {
        // Move 100 meters in 5 seconds = 20 m/s = 72 km/h
        val isDeviation = LocationEngine.detectRouteDeviation(
            prevLat = 12.9716, prevLng = 77.5946,
            currLat = 12.9725, currLng = 77.5946,
            elapsedMs = 5000L
        )
        assertTrue("Speed of 72 km/h should trigger route deviation", isDeviation)
    }
}

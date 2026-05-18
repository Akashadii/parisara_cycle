package com.parisara.cycle.util

object Constants {
    const val DIRECTIONS_BASE_URL = "https://maps.googleapis.com/maps/api/"
    const val RIDE_LOCATION_INTERVAL = 5000L
    const val BUDDY_LOCATION_INTERVAL = 10000L
    const val BUDDY_STALE_THRESHOLD = 120000L
    const val FIREBASE_DANGER_PINS = "danger_pins"
    const val FIREBASE_BUDDY_SESSIONS = "buddy_sessions"
    const val PITSTOP_CACHE_DURATION = 3600000L
    const val GEMINI_MODEL_NAME = "gemini-1.5-flash"
    const val GEMINI_MAX_TOKENS = 300
    const val GEMINI_TEMPERATURE = 0.7f
    const val MAPS_API_URL = "https://maps.googleapis.com/maps/api/"
    const val PLACES_API_URL = "https://maps.googleapis.com/maps/api/"
}
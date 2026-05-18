package com.parisara.cycle.domain.model

enum class HazardType(val label: String, val colorHex: Long) {
    POTHOLE("Pothole", 0xFFE53935),
    DANGEROUS_INTERSECTION("Dangerous Intersection", 0xFFFF6F00),
    ROAD_BLOCKAGE("Road Blockage", 0xFFFDD835),
    BROKEN_PATH("Broken Path", 0xFF8E24AA)
}
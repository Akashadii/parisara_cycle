package com.parisara.cycle.util

object Co2Calculator {
    private const val GRAMS_PER_KM = 120

    fun calculate(distanceKm: Double): Int {
        return (distanceKm * GRAMS_PER_KM).toInt()
    }

    fun format(grams: Int): String {
        return if (grams < 1000) {
            "${grams}g CO2 saved"
        } else {
            "${"%.1f".format(grams / 1000.0)}kg CO2 saved"
        }
    }

    fun formatKg(grams: Int): String {
        val kg = grams / 1000.0
        return if (kg < 1.0) {
            "${grams}g"
        } else {
            "${"%.2f".format(kg)}kg"
        }
    }
}
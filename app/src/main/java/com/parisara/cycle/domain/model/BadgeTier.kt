package com.parisara.cycle.domain.model

enum class BadgeTier(val label: String, val minKg: Int, val icon: String) {
    SEEDLING("Seedling", 0, "🌱"),
    SAPLING("Sapling", 1, "🌿"),
    TREE("Tree", 10, "🌳"),
    FOREST_GUARDIAN("Forest Guardian", 50, "🌲");

    companion object {
        fun fromCo2Grams(grams: Int): BadgeTier {
            val kg = grams / 1000
            return when {
                kg >= 50 -> FOREST_GUARDIAN
                kg >= 10 -> TREE
                kg >= 1 -> SAPLING
                else -> SEEDLING
            }
        }

        fun progressToNext(current: BadgeTier, totalCo2Grams: Int): Float {
            val currentKg = totalCo2Grams / 1000.0
            return when (current) {
                SEEDLING -> (currentKg / 1.0).coerceIn(0.0, 1.0).toFloat()
                SAPLING -> ((currentKg - 1) / 9.0).coerceIn(0.0, 1.0).toFloat()
                TREE -> ((currentKg - 10) / 40.0).coerceIn(0.0, 1.0).toFloat()
                FOREST_GUARDIAN -> 1.0f
            }
        }

        fun nextBadge(current: BadgeTier): BadgeTier? {
            return when (current) {
                SEEDLING -> SAPLING
                SAPLING -> TREE
                TREE -> FOREST_GUARDIAN
                FOREST_GUARDIAN -> null
            }
        }

        fun kgToNext(current: BadgeTier, totalCo2Grams: Int): Double {
            val currentKg = totalCo2Grams / 1000.0
            return when (current) {
                SEEDLING -> 1.0 - currentKg
                SAPLING -> 10.0 - currentKg
                TREE -> 50.0 - currentKg
                FOREST_GUARDIAN -> 0.0
            }
        }
    }
}
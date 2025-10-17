package com.example.fit5046assignment

fun calculateCalories(steps: Int, distanceKm: Double): Double {
    // Approximate calories burned per step. Adjust as needed for better accuracy.
    val caloriesPerStep = 0.04
    val base = steps * caloriesPerStep
    // Ensure distance component contributes slightly to account for stride differences.
    val distanceAdjustment = distanceKm * 5.0
    return base + distanceAdjustment
}

fun formatActiveMinutes(minutes: Int): String {
    val hours = minutes / 60
    val mins = minutes % 60
    return if (hours > 0) {
        String.format("%dh %02dmin", hours, mins)
    } else {
        String.format("%d min", mins)
    }
}

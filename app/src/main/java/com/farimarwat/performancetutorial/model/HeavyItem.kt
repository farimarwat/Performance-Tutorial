package com.farimarwat.performancetutorial.model

data class HeavyItem(
    val id: Int,
    val title: String,
    val description: String,
    val computedHash: String,
    val timestamp: Long,
    // Pre-formatted fields — ready for the adapter
    val formattedTitle: String = "",
    val formattedTimestamp: String = "",
    val formattedHash: String = ""
)
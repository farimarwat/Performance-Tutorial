package com.farimarwat.performancetutorial.model

data class HeavyItem(
    val id: Int,
    val title: String,
    val description: String,
    val computedHash: String,    // computed via expensive operation
    val timestamp: Long
)
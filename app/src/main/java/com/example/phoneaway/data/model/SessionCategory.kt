package com.example.phoneaway.data.model

enum class SessionCategory(
    val displayName: String,
    val shortCode: String
) {
    GENERAL("General", "GN"),
    STUDY("Study", "ST"),
    WORK("Work", "WK"),
    EXERCISE("Exercise", "EX"),
    MEDITATION("Meditation", "MD"),
    SLEEP("Sleep", "SL"),
    SOCIAL("Social", "SO"),
    OUTDOORS("Outdoors", "OD"),
    MEAL("Meal", "ML"),
    READING("Reading", "RD");

    companion object {
        fun fromName(name: String): SessionCategory {
            return entries.find { it.name == name || it.displayName.equals(name, ignoreCase = true) } ?: GENERAL
        }
    }
}

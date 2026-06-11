package com.example.phoneaway.data.model

enum class SessionCategory(
    val displayName: String,
    val emoji: String
) {
    GENERAL("General", "📱"),
    STUDY("Study", "📚"),
    WORK("Work", "💼"),
    EXERCISE("Exercise", "🏃"),
    MEDITATION("Meditation", "🧘"),
    SLEEP("Sleep", "😴"),
    SOCIAL("Social", "👥"),
    OUTDOORS("Outdoors", "🌳"),
    MEAL("Meal", "🍽️"),
    READING("Reading", "📖");

    companion object {
        fun fromName(name: String): SessionCategory {
            return entries.find { it.name == name } ?: GENERAL
        }
    }
}

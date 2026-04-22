package com.vibecheck.app.data.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp

data class Place(
    val id: String = "",
    val name: String = "",
    val area: String = "",
    val emoji: String = "📍",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    var vibeScore: Int = 0,
    var currentVibe: String = "",
    var activeUsers: Int = 0
)

data class Vibe(
    @DocumentId val id: String = "",
    val placeId: String = "",
    val placeName: String = "",
    val vibeType: String = "",
    val intensity: Int = 50,
    val message: String = "",
    val userId: String = "",
    val userName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

enum class VibeType(val label: String, val emoji: String, val color: String) {
    FIRE    ("Ardiendo",  "🔥", "#E07E6A"),
    TRENDY  ("De moda",   "✨", "#A98FD4"),
    PARTY   ("Fiesta",    "🎉", "#E8C96A"),
    CHILL   ("Relajado",  "🌿", "#7AAB8A"),
    QUIET   ("Tranquilo", "☕", "#6AADD4"),
    DEAD    ("Muerto",    "😴", "#AAAAAA");

    val fullLabel get() = "$emoji $label"
}

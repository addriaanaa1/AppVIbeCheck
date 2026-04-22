package com.vibecheck.app.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.vibecheck.app.data.model.Place
import com.vibecheck.app.data.model.Vibe
import kotlinx.coroutines.tasks.await

class VibeRepository {

    private val auth = FirebaseAuth.getInstance()
    private val db   = FirebaseFirestore.getInstance()

    // ── Auth ──────────────────────────────────────────────
    val currentUser get() = auth.currentUser

    suspend fun loginWithEmail(email: String, password: String) =
        auth.signInWithEmailAndPassword(email, password).await()

    suspend fun registerWithEmail(name: String, email: String, password: String) =
        auth.createUserWithEmailAndPassword(email, password).await().also { result ->
            result.user?.updateProfile(
                com.google.firebase.auth.userProfileChangeRequest { displayName = name }
            )?.await()
        }

    suspend fun loginWithGoogle(idToken: String) =
        auth.signInWithCredential(GoogleAuthProvider.getCredential(idToken, null)).await()

    fun logout() = auth.signOut()

    // ── Places ────────────────────────────────────────────
    suspend fun getPlaces(): List<Place> {
        return try {
            db.collection("places")
                .orderBy("vibeScore", Query.Direction.DESCENDING)
                .get().await()
                .documents.mapNotNull { it.toObject(Place::class.java)?.copy(id = it.id) }
        } catch (e: Exception) {
            // Retorna lugares demo si Firestore no está configurado
            getDemoPlaces()
        }
    }

    // ── Vibes ─────────────────────────────────────────────
    suspend fun saveVibe(vibe: Vibe): Boolean {
        return try {
            val docRef = db.collection("vibes").add(vibe).await()
            // Actualizar score del lugar
            db.collection("places").document(vibe.placeId)
                .update("vibeScore", com.google.firebase.firestore.FieldValue.increment(vibe.intensity.toLong()))
                .await()
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun getVibesForPlace(placeId: String): List<Vibe> {
        return try {
            db.collection("vibes")
                .whereEqualTo("placeId", placeId)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(20)
                .get().await()
                .documents.mapNotNull { it.toObject(Vibe::class.java) }
        } catch (e: Exception) {
            emptyList()
        }
    }

    // ── Demo data (sin Firebase) ──────────────────────────
    fun getDemoPlaces() = listOf(
        Place("p1", "Zona Gastro Angelópolis", "Angelópolis", "🍜", 19.0231, -98.2389, 94, "🔥 Ardiendo", 38),
        Place("p2", "Parque Lineal",           "Angelópolis", "🌿", 19.0267, -98.2344, 68, "🌿 Relajado",  22),
        Place("p3", "Zócalo de Puebla",        "Centro Hist.", "🎀", 19.0433, -98.1980, 87, "✨ De moda",   55),
        Place("p4", "Café Quinto Piso",        "Cholula",     "☕", 19.0589, -98.3073, 44, "☕ Tranquilo",  9),
        Place("p5", "Rooftop La Estrella",     "Centro",      "🌙", 19.0401, -98.2012, 96, "🎉 Fiesta",    73),
        Place("p6", "Antro Distrito",          "Reserva",     "🎵", 19.0050, -98.2350, 82, "🔥 Ardiendo",  41)
    )
}

package com.vibecheck.app.ui.map

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vibecheck.app.data.model.Place
import com.vibecheck.app.data.model.Vibe
import com.vibecheck.app.data.repository.VibeRepository
import kotlinx.coroutines.launch

class MainViewModel : ViewModel() {

    private val repo = VibeRepository()

    private val _places = MutableLiveData<List<Place>>()
    val places: LiveData<List<Place>> = _places

    private val _vibeResult = MutableLiveData<Boolean>()
    val vibeResult: LiveData<Boolean> = _vibeResult

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading

    val currentUser get() = repo.currentUser

    init { loadPlaces() }

    fun loadPlaces() {
        viewModelScope.launch {
            _loading.value = true
            _places.value = repo.getPlaces()
            _loading.value = false
        }
    }

    fun submitVibe(place: Place, vibeType: String, intensity: Int, message: String) {
        val user = repo.currentUser ?: run { _vibeResult.value = false; return }
        val vibe = Vibe(
            placeId   = place.id,
            placeName = place.name,
            vibeType  = vibeType,
            intensity = intensity,
            message   = message,
            userId    = user.uid,
            userName  = user.displayName ?: user.email ?: "Anónimo"
        )
        viewModelScope.launch {
            val success = repo.saveVibe(vibe)
            if (success) {
                // Actualizar score localmente
                val updated = _places.value?.map {
                    if (it.id == place.id) it.copy(vibeScore = it.vibeScore + intensity / 10)
                    else it
                }
                _places.value = updated ?: emptyList()
            }
            _vibeResult.value = success
        }
    }

    fun logout() = repo.logout()
}

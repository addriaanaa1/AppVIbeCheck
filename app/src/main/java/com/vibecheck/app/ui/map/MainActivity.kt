package com.vibecheck.app.ui.map

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.*
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.vibecheck.app.R
import com.vibecheck.app.data.model.Place
import com.vibecheck.app.databinding.ActivityMainBinding
import com.vibecheck.app.ui.auth.AuthActivity
import com.vibecheck.app.ui.vibes.PlacesAdapter
import com.vibecheck.app.ui.vibes.VibeBottomSheet

class MainActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: MainViewModel by viewModels()
    private var googleMap: GoogleMap? = null
    private val markers = mutableMapOf<String, Marker>()

    private val authLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            updateUserUI()
            showToast("¡Bienvenida! 🎉")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupMap()
        setupRecyclerView()
        setupButtons()
        observeViewModel()
        updateUserUI()
    }

    private fun setupMap() {
        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.mapFragment) as SupportMapFragment
        mapFragment.getMapAsync(this)
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map
        map.uiSettings.apply {
            isZoomControlsEnabled    = true
            isMyLocationButtonEnabled = true
            isMapToolbarEnabled      = false
        }
        // Estilo personalizado beige/soft
        try {
            map.setMapStyle(MapStyleOptions.loadRawResourceStyle(this, R.raw.map_style))
        } catch (e: Exception) { /* usa estilo por defecto */ }

        // Centra en Puebla
        map.moveCamera(CameraUpdateFactory.newLatLngZoom(LatLng(19.0414, -98.2063), 13f))

        // Agregar marcadores cuando lleguen los lugares
        viewModel.places.value?.let { addMarkersToMap(it) }
    }

    private fun addMarkersToMap(places: List<Place>) {
        googleMap?.let { map ->
            markers.values.forEach { it.remove() }
            markers.clear()
            places.forEach { place ->
                val pos = LatLng(place.latitude, place.longitude)
                val marker = map.addMarker(
                    MarkerOptions()
                        .position(pos)
                        .title(place.name)
                        .snippet("${place.currentVibe} · ${place.vibeScore} pts")
                        .icon(BitmapDescriptorFactory.defaultMarker(
                            when {
                                place.vibeScore > 80 -> BitmapDescriptorFactory.HUE_RED
                                place.vibeScore > 50 -> BitmapDescriptorFactory.HUE_YELLOW
                                else -> BitmapDescriptorFactory.HUE_CYAN
                            }
                        ))
                )
                marker?.let { markers[place.id] = it }
            }
            map.setOnMarkerClickListener { m ->
                val place = places.find { it.name == m.title }
                place?.let { openVibeSheet(it) }
                false
            }
        }
    }

    private fun setupRecyclerView() {
        binding.rvPlaces.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
    }

    private fun setupButtons() {
        binding.btnLogin.setOnClickListener {
            if (viewModel.currentUser != null) {
                viewModel.logout()
                updateUserUI()
                showToast("Sesión cerrada 👋")
            } else {
                authLauncher.launch(Intent(this, AuthActivity::class.java))
            }
        }
        binding.fabVibe.setOnClickListener {
            val places = viewModel.places.value
            if (places.isNullOrEmpty()) return@setOnClickListener
            if (viewModel.currentUser == null) {
                showToast("Inicia sesión para dejar una vibra 🔐")
                authLauncher.launch(Intent(this, AuthActivity::class.java))
                return@setOnClickListener
            }
            openVibeSheet(places.first())
        }
    }

    private fun openVibeSheet(place: Place) {
        if (viewModel.currentUser == null) {
            showToast("Inicia sesión para dejar una vibra 🔐")
            authLauncher.launch(Intent(this, AuthActivity::class.java))
            return
        }
        VibeBottomSheet.newInstance(place) { vibeType, intensity, message ->
            viewModel.submitVibe(place, vibeType, intensity, message)
        }.show(supportFragmentManager, "VibeSheet")
    }

    private fun observeViewModel() {
        viewModel.places.observe(this) { places ->
            // Actualizar RecyclerView
            binding.rvPlaces.adapter = PlacesAdapter(places) { place ->
                // Zoom al lugar en el mapa
                googleMap?.animateCamera(
                    CameraUpdateFactory.newLatLngZoom(LatLng(place.latitude, place.longitude), 16f)
                )
                openVibeSheet(place)
            }
            // Actualizar marcadores
            addMarkersToMap(places)
            // Stats
            binding.tvActiveUsers.text = places.sumOf { it.activeUsers }.toString()
            binding.tvPlacesCount.text = places.size.toString()
        }

        viewModel.loading.observe(this) { loading ->
            binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
        }

        viewModel.vibeResult.observe(this) { success ->
            if (success) showToast("¡Vibra publicada! 🔥")
            else showToast("Error al guardar. Intenta de nuevo.")
        }
    }

    private fun updateUserUI() {
        val user = viewModel.currentUser
        if (user != null) {
            binding.btnLogin.text = "Salir"
            binding.tvUserName.text = user.displayName ?: user.email?.split("@")?.first() ?: "Tú"
            binding.tvUserName.visibility = View.VISIBLE
        } else {
            binding.btnLogin.text = "Iniciar sesión"
            binding.tvUserName.visibility = View.GONE
        }
    }

    private fun showToast(msg: String) = Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
}

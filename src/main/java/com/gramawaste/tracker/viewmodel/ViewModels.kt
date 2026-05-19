package com.gramawaste.tracker.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.maps.model.LatLng
import com.gramawaste.tracker.model.Blackspot
import com.gramawaste.tracker.model.TractorLocation
import com.gramawaste.tracker.repository.WasteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.math.*

class MapViewModel : ViewModel() {

    private val repo = WasteRepository()

    // Tractor state
    private val _tractorLocation = MutableStateFlow<TractorLocation?>(null)
    val tractorLocation: StateFlow<TractorLocation?> = _tractorLocation.asStateFlow()

    // Blackspots state
    private val _blackspots = MutableStateFlow<List<Blackspot>>(emptyList())
    val blackspots: StateFlow<List<Blackspot>> = _blackspots.asStateFlow()

    // Arrival alert state
    private val _arrivalAlert = MutableStateFlow<String?>(null)
    val arrivalAlert: StateFlow<String?> = _arrivalAlert.asStateFlow()

    // User location (set from UI)
    var userLatLng: LatLng? = null

    init {
        observeTractor()
        observeBlackspots()
    }

    private fun observeTractor() {
        viewModelScope.launch {
            repo.tractorLocationFlow().collect { loc ->
                _tractorLocation.value = loc
                loc?.let { checkArrivalAlert(it) }
            }
        }
    }

    private fun observeBlackspots() {
        viewModelScope.launch {
            repo.blackspotsFlow().collect { list ->
                _blackspots.value = list
            }
        }
    }

    private fun checkArrivalAlert(loc: TractorLocation) {
        val user = userLatLng ?: return
        val distanceKm = haversineKm(
            user.latitude, user.longitude,
            loc.latitude, loc.longitude
        )
        _arrivalAlert.value = when {
            distanceKm < 0.2 -> "Tractor is very close! Go outside now."
            distanceKm < 0.5 -> "Tractor is 2 streets away — be ready!"
            else -> null
        }
    }

    fun dismissAlert() { _arrivalAlert.value = null }

    // Haversine formula — calculates distance between two lat/lng points
    private fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2)
        return r * 2 * atan2(sqrt(a), sqrt(1 - a))
    }
}

class BlackspotViewModel : ViewModel() {
    private val repo = WasteRepository()

    private val _submitState = MutableStateFlow<SubmitState>(SubmitState.Idle)
    val submitState: StateFlow<SubmitState> = _submitState.asStateFlow()

    fun submitReport(blackspot: Blackspot, photoBytes: ByteArray?) {
        viewModelScope.launch {
            _submitState.value = SubmitState.Loading
            val result = repo.submitBlackspot(blackspot, photoBytes)
            _submitState.value = if (result.isSuccess)
                SubmitState.Success else SubmitState.Error("Failed to submit. Try again.")
        }
    }

    fun resetState() { _submitState.value = SubmitState.Idle }
}

sealed class SubmitState {
    object Idle    : SubmitState()
    object Loading : SubmitState()
    object Success : SubmitState()
    data class Error(val message: String) : SubmitState()
}

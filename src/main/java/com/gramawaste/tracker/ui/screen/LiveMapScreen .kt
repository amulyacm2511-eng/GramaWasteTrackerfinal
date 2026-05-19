package com.gramawaste.tracker.ui.screen

import android.Manifest
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.accompanist.permissions.*
import com.google.android.gms.maps.model.*
import com.google.maps.android.compose.*
import com.gramawaste.tracker.viewmodel.MapViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun LiveMapScreen(
    onBack: () -> Unit,
    vm: MapViewModel = viewModel()
) {
    val tractorLoc by vm.tractorLocation.collectAsState()
    val blackspots  by vm.blackspots.collectAsState()
    val alert       by vm.arrivalAlert.collectAsState()

    // Location Permission State
    val locationPermissionsState = rememberMultiplePermissionsState(
        listOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
    )

    // Request permissions on launch
    LaunchedEffect(Unit) {
        locationPermissionsState.launchMultiplePermissionRequest()
    }

    // Default camera position — Bangalore area (update for your village)
    val cameraState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(LatLng(12.9716, 77.5946), 14f)
    }

    // Move camera when tractor moves
    LaunchedEffect(tractorLoc) {
        tractorLoc?.let {
            cameraState.position = CameraPosition.fromLatLngZoom(
                LatLng(it.latitude, it.longitude), 15f
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Live Tractor Map") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF2E7D32),
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {

            // Google Map
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraState,
                properties = MapProperties(
                    isMyLocationEnabled = locationPermissionsState.allPermissionsGranted ||
                                         locationPermissionsState.permissions.any { it.status.isGranted }
                ),
                uiSettings = MapUiSettings(
                    myLocationButtonEnabled = locationPermissionsState.allPermissionsGranted ||
                                             locationPermissionsState.permissions.any { it.status.isGranted }
                )
            ) {
                // Tractor marker
                tractorLoc?.let { loc ->
                    Marker(
                        state = MarkerState(LatLng(loc.latitude, loc.longitude)),
                        title = "Kachara Gaadi",
                        snippet = "Driver: ${loc.driverName} • ${if (loc.isActive) "Active" else "Inactive"}",
                        icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN)
                    )
                }

                // Blackspot markers
                blackspots.forEach { spot ->
                    Marker(
                        state = MarkerState(LatLng(spot.latitude, spot.longitude)),
                        title = "Blackspot",
                        snippet = spot.description,
                        icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED)
                    )
                }
            }

            // Tractor info card at bottom
            tractorLoc?.let { loc ->
                Card(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(16.dp),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("🚛", fontSize = 36.sp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Kachara Gaadi", fontWeight = FontWeight.Bold)
                            Text("Driver: ${loc.driverName}", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("Speed: ${loc.speed.toInt()} km/h", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Badge(containerColor = if (loc.isActive) Color(0xFF2E7D32) else Color.Gray) {
                            Text(if (loc.isActive) "Active" else "Off", color = Color.White, modifier = Modifier.padding(4.dp))
                        }
                    }
                }
            }

            // Arrival alert banner at top
            AnimatedVisibility(
                visible = alert != null,
                modifier = Modifier.align(Alignment.TopCenter).padding(top = 8.dp),
                enter = slideInVertically() + fadeIn(),
                exit  = slideOutVertically() + fadeOut()
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF176)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("⚠️", fontSize = 24.sp)
                        Spacer(Modifier.width(8.dp))
                        Text(alert ?: "", modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold, color = Color(0xFF5D4037))
                        IconButton(onClick = { vm.dismissAlert() }) {
                            Icon(Icons.Default.Close, contentDescription = "Dismiss", tint = Color(0xFF5D4037))
                        }
                    }
                }
            }
        }
    }
}

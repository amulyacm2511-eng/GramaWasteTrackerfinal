package com.gramawaste.tracker.ui.screen

import android.Manifest
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import com.gramawaste.tracker.model.Blackspot
import com.gramawaste.tracker.model.TractorLocation
import com.gramawaste.tracker.viewmodel.MapViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun AdminMapScreen(
    onBack: () -> Unit,
    vm: MapViewModel = viewModel()
) {
    val blackspots by vm.blackspots.collectAsState()
    val tractorLoc by vm.tractorLocation.collectAsState()

    var selectedSpot by remember { mutableStateOf<Blackspot?>(null) }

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

    val cameraState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(LatLng(12.9716, 77.5946), 13f)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Panchayat Admin Map")
                        Text("${blackspots.size} blackspots reported", fontSize = 12.sp, color = Color(0xFFEF9A9A))
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) { 
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White) 
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF6A1B9A),
                    titleContentColor = Color.White
                )
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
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
                        state = rememberMarkerState(position = LatLng(loc.latitude, loc.longitude)),
                        title = "Tractor",
                        icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE)
                    )
                }

                // Blackspot markers
                for (spot in blackspots) {
                    val hue = when (spot.status) {
                        Blackspot.STATUS_PENDING     -> BitmapDescriptorFactory.HUE_RED
                        Blackspot.STATUS_IN_PROGRESS -> BitmapDescriptorFactory.HUE_ORANGE
                        Blackspot.STATUS_RESOLVED    -> BitmapDescriptorFactory.HUE_GREEN
                        else                         -> BitmapDescriptorFactory.HUE_YELLOW
                    }
                    Marker(
                        state = rememberMarkerState(key = spot.id, position = LatLng(spot.latitude, spot.longitude)),
                        title = "Blackspot — ${spot.status}",
                        snippet = spot.description,
                        icon = BitmapDescriptorFactory.defaultMarker(hue),
                        onClick = { 
                            selectedSpot = spot
                            false 
                        }
                    )
                }
            }

            // Legend
            Card(
                modifier = Modifier.align(Alignment.TopEnd).padding(8.dp),
                shape = RoundedCornerShape(8.dp),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Legend", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    LegendRow("🔴", "Pending")
                    LegendRow("🟠", "In Progress")
                    LegendRow("🟢", "Resolved")
                    LegendRow("🔵", "Tractor")
                }
            }

            // Stats bar at bottom
            Card(
                modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(16.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatItem("Total", blackspots.size.toString(), Color(0xFF6A1B9A))
                    StatItem("Pending", blackspots.count { it.status == Blackspot.STATUS_PENDING }.toString(), Color(0xFFC62828))
                    StatItem("Resolved", blackspots.count { it.status == Blackspot.STATUS_RESOLVED }.toString(), Color(0xFF2E7D32))
                }
            }
        }
    }
}

@Composable
fun LegendRow(icon: String, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(icon, fontSize = 12.sp)
        Spacer(Modifier.width(4.dp))
        Text(label, fontSize = 11.sp)
    }
}

@Composable
fun StatItem(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = color)
        Text(label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

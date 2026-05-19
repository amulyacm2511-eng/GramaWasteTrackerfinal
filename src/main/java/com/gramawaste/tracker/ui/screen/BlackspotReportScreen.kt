package com.gramawaste.tracker.ui.screen

import android.Manifest
import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.rememberAsyncImagePainter
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import com.google.android.gms.location.LocationServices
import com.gramawaste.tracker.model.Blackspot

import com.gramawaste.tracker.viewmodel.BlackspotViewModel
import com.gramawaste.tracker.viewmodel.SubmitState
import java.io.File

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun BlackspotReportScreen(
    onBack: () -> Unit,
    vm: BlackspotViewModel = viewModel()
) {
    val context = LocalContext.current
    val submitState by vm.submitState.collectAsState()

    var description by remember { mutableStateOf("") }
    var reporterName by remember { mutableStateOf("") }
    var photoUri    by remember { mutableStateOf<Uri?>(null) }
    var latitude    by remember { mutableStateOf(0.0) }
    var longitude   by remember { mutableStateOf(0.0) }
    var locationText by remember { mutableStateOf("Tap to get location") }

    val permissions = rememberMultiplePermissionsState(
        listOf(Manifest.permission.CAMERA, Manifest.permission.ACCESS_FINE_LOCATION)
    )

    // Camera launcher
    val cameraFile = remember { File(context.cacheDir, "blackspot_${System.currentTimeMillis()}.jpg") }
    val cameraUri  = FileProvider.getUriForFile(context, "com.gramawaste.tracker.provider", cameraFile)
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        if (ok) photoUri = cameraUri
    }

    // Location fetcher
    fun fetchLocation() {
        val fused = LocationServices.getFusedLocationProviderClient(context)
        try {
            fused.lastLocation.addOnSuccessListener { loc ->
                if (loc != null) {
                    latitude     = loc.latitude
                    longitude    = loc.longitude
                    locationText = "%.4f, %.4f".format(loc.latitude, loc.longitude)
                }
            }
        } catch (e: SecurityException) { locationText = "Permission denied" }
    }

    // Handle success
    if (submitState is SubmitState.Success) {
        AlertDialog(
            onDismissRequest = { vm.resetState(); onBack() },
            title = { Text("Report Submitted!") },
            text  = { Text("Your blackspot report has been sent to the Panchayat. Thank you!") },
            confirmButton = {
                TextButton(onClick = { vm.resetState(); onBack() }) { Text("OK") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Report Blackspot") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back") }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFFC62828),
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (!permissions.allPermissionsGranted) {
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0))) {
                    Column(Modifier.padding(16.dp)) {
                        Text("Permissions needed", fontWeight = FontWeight.Bold)
                        Text("Camera and location access required to report a blackspot.", fontSize = 13.sp)
                        Spacer(Modifier.height(8.dp))
                        Button(onClick = { permissions.launchMultiplePermissionRequest() }) {
                            Text("Grant Permissions")
                        }
                    }
                }
            }

            // Photo section
            Text("📸 Take Photo", fontWeight = FontWeight.SemiBold)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, Color.LightGray, RoundedCornerShape(12.dp))
                    .clickable { if (permissions.allPermissionsGranted) cameraLauncher.launch(cameraUri) },
                contentAlignment = Alignment.Center
            ) {
                if (photoUri != null) {
                    Image(
                        painter = rememberAsyncImagePainter(photoUri),
                        contentDescription = "Blackspot photo",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.AddCircle, contentDescription = null, modifier = Modifier.size(48.dp), tint = Color.Gray)
                        Text("Tap to take photo", color = Color.Gray)
                    }
                }
            }

            // Location section
            Text("📍 Location", fontWeight = FontWeight.SemiBold)
            OutlinedButton(
                onClick = { if (permissions.allPermissionsGranted) fetchLocation() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.LocationOn, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(locationText)
            }

            // Description
            Text("📝 Description", fontWeight = FontWeight.SemiBold)
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Describe the garbage problem...") },
                minLines = 3
            )

            // Name
            Text("👤 Your Name", fontWeight = FontWeight.SemiBold)
            OutlinedTextField(
                value = reporterName,
                onValueChange = { reporterName = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Enter your name") },
                singleLine = true
            )

            // Submit
            Button(
                onClick = {
                    val blackspot = Blackspot(
                        latitude = latitude,
                        longitude = longitude,
                        description = description,
                        reportedBy = reporterName,
                        timestamp = System.currentTimeMillis()
                    )
                    val photoBytes = if (photoUri != null) {
                        context.contentResolver.openInputStream(photoUri!!)?.readBytes()
                    } else null
                    vm.submitReport(blackspot, photoBytes)
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                enabled = description.isNotBlank() && latitude != 0.0 && submitState !is SubmitState.Loading,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828))
            ) {
                if (submitState is SubmitState.Loading) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White)
                } else {
                    Text("Submit Report to Panchayat", fontWeight = FontWeight.Bold)
                }
            }

            if (submitState is SubmitState.Error) {
                Text((submitState as SubmitState.Error).message, color = Color.Red, fontSize = 13.sp)
            }
        }
    }
}

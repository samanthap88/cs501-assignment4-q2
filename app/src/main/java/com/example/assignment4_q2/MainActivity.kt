package com.example.assignment4_q2

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.example.assignment4_q2.ui.theme.Assignment4Q2Theme
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import android.annotation.SuppressLint
import android.location.Location


import java.util.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Assignment4Q2Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    LocationMapScreen(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun LocationMapScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current

    var userLocation by remember { mutableStateOf<LatLng?>(null) }
    val markers = remember { mutableStateListOf<LatLng>() }

    val requestPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted ->
            if (granted) {
                fetchUserLocation(context) { userLocation = it }
            } else {
                Toast.makeText(
                    context,
                    "Location permission required",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    )

    LaunchedEffect(Unit) {
        if (ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            fetchUserLocation(context) { userLocation = it }
        } else {
            requestPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    userLocation?.let { location ->
        val cameraState = rememberCameraPositionState {
            position = CameraPosition.fromLatLngZoom(location, 15f)
        }

        GoogleMap(
            modifier = modifier,
            cameraPositionState = cameraState,
            onMapClick = { latLng -> markers.add(latLng) }
        ) {
            Marker(
                state = MarkerState(position = location),
                title = "You are here"
            )

            markers.forEach {
                Marker(
                    state = MarkerState(position = it),
                    title = "Custom Marker"
                )
            }
        }

        LaunchedEffect(location) {
            val geocoder = Geocoder(context, Locale.getDefault())
            val addresses = geocoder.getFromLocation(location.latitude, location.longitude, 1)
            if (!addresses.isNullOrEmpty()) {
                Toast.makeText(
                    context,
                    "Address: ${addresses[0].getAddressLine(0)}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
}

@SuppressLint("MissingPermission")
fun fetchUserLocation(context: Context, onLocationFetched: (LatLng) -> Unit) {

    if (ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) != PackageManager.PERMISSION_GRANTED
    ) {
        return
    }

    val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
    fusedLocationClient.lastLocation.addOnSuccessListener { location: Location? ->
        if (location != null) onLocationFetched(LatLng(location.latitude, location.longitude))
    }
}
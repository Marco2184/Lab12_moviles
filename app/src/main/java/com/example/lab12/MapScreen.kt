package com.example.lab12

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.google.android.gms.location.CurrentLocationRequest
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.BitmapDescriptor
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapType
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.Polygon
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberMarkerState

@SuppressLint("MissingPermission")
@Composable
fun MapScreen() {
    val context = LocalContext.current
    val tecsupLocation = LatLng(-12.0461, -76.9757)
    val cameraPositionState = rememberCameraPositionState {
        position = com.google.android.gms.maps.model.CameraPosition.fromLatLngZoom(tecsupLocation, 15f)
    }

    var mapType by remember { mutableStateOf(MapType.NORMAL) }
    var userLocation by remember { mutableStateOf<LatLng?>(null) }
    var permisoOtorgado by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        permisoOtorgado = isGranted
    }

    // Verificar permiso al iniciar
    LaunchedEffect(Unit) {
        val tienePermiso = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (tienePermiso) {
            permisoOtorgado = true
        } else {
            permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    // Obtener ubicación actual cuando se tiene permiso
    LaunchedEffect(permisoOtorgado) {
        if (permisoOtorgado) {
            val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)

            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                if (location != null) {
                    val latLng = LatLng(location.latitude, location.longitude)
                    userLocation = latLng
                    cameraPositionState.move(CameraUpdateFactory.newLatLngZoom(latLng, 15f))
                } else {
                    // Fallback si lastLocation es null (común en emulador)
                    val request = CurrentLocationRequest.Builder()
                        .setPriority(Priority.PRIORITY_HIGH_ACCURACY)
                        .build()
                    fusedLocationClient.getCurrentLocation(request, null)
                        .addOnSuccessListener { loc ->
                            loc?.let {
                                val latLng = LatLng(it.latitude, it.longitude)
                                userLocation = latLng
                                cameraPositionState.move(
                                    CameraUpdateFactory.newLatLngZoom(latLng, 15f)
                                )
                            }
                        }
                }
            }
        }
    }

    val mallAventuraPolygon = listOf(
        LatLng(-16.432292, -71.509145),
        LatLng(-16.432757, -71.509626),
        LatLng(-16.433013, -71.509310),
        LatLng(-16.432566, -71.508853)
    )
    val parqueLambramaniPolygon = listOf(
        LatLng(-16.422704, -71.530830),
        LatLng(-16.422920, -71.531340),
        LatLng(-16.423264, -71.531110),
        LatLng(-16.423050, -71.530600)
    )
    val plazaDeArmasPolygon = listOf(
        LatLng(-16.398866, -71.536961),
        LatLng(-16.398744, -71.536529),
        LatLng(-16.399178, -71.536289),
        LatLng(-16.399299, -71.536721)
    )

    Box(modifier = Modifier.fillMaxSize()) {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
            properties = MapProperties(
                mapType = mapType,
                isMyLocationEnabled = permisoOtorgado
            ),
            uiSettings = MapUiSettings(
                zoomControlsEnabled = false,
                myLocationButtonEnabled = false
            )
        ) {
            // Marcador en la ubicación del usuario
            userLocation?.let { location ->
                Marker(
                    state = rememberMarkerState(position = location),
                    icon = crearIconoUsuario(),
                    title = "Mi ubicación",
                    snippet = "Estás aquí"
                )
            }

            // Polígonos
            Polygon(
                points = plazaDeArmasPolygon,
                strokeColor = Color.Red,
                fillColor = Color.Blue.copy(alpha = 0.4f),
                strokeWidth = 5f
            )
            Polygon(
                points = parqueLambramaniPolygon,
                strokeColor = Color.Red,
                fillColor = Color.Blue.copy(alpha = 0.4f),
                strokeWidth = 5f
            )
            Polygon(
                points = mallAventuraPolygon,
                strokeColor = Color.Red,
                fillColor = Color.Blue.copy(alpha = 0.4f),
                strokeWidth = 5f
            )
        }

        // Botón "Mi ubicación" — esquina superior derecha
        userLocation?.let { loc ->
            Button(
                onClick = {
                    cameraPositionState.move(CameraUpdateFactory.newLatLngZoom(loc, 15f))
                },
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2196F3)),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 12.dp, end = 10.dp)
            ) {
                Text("📍 Mi ubicación", fontSize = 12.sp, color = Color.White)
            }
        }

        // Botones zoom +/-
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 10.dp, bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Button(
                onClick = {
                    val currentZoom = cameraPositionState.position.zoom
                    cameraPositionState.move(CameraUpdateFactory.zoomTo(currentZoom + 1f))
                },
                shape = RoundedCornerShape(4.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                modifier = Modifier.size(width = 36.dp, height = 36.dp),
                contentPadding = PaddingValues(0.dp)
            ) {
                Text("+", fontSize = 22.sp, color = Color.Black)
            }
            Button(
                onClick = {
                    val currentZoom = cameraPositionState.position.zoom
                    cameraPositionState.move(CameraUpdateFactory.zoomTo(currentZoom - 1f))
                },
                shape = RoundedCornerShape(4.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                modifier = Modifier.size(width = 36.dp, height = 36.dp),
                contentPadding = PaddingValues(0.dp)
            ) {
                Text("−", fontSize = 22.sp, color = Color.Black)
            }
        }

        // Botones tipo de mapa
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val tipos = listOf(
                "Normal"   to MapType.NORMAL,
                "Híbrido"  to MapType.HYBRID,
                "Terreno"  to MapType.TERRAIN,
                "Satélite" to MapType.SATELLITE
            )
            tipos.forEach { (nombre, tipo) ->
                Button(
                    onClick = { mapType = tipo },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (mapType == tipo) Color(0xFF1565C0) else Color(0xFF42A5F5)
                    )
                ) {
                    Text(text = nombre, fontSize = 11.sp, maxLines = 1)
                }
            }
        }
    }
}

fun crearIconoUsuario(): BitmapDescriptor {
    val size = 70
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val cx = size / 2f
    val cy = size / 2f

    canvas.drawCircle(cx, cy, size / 2f, Paint().apply {
        color = android.graphics.Color.WHITE; isAntiAlias = true
    })
    canvas.drawCircle(cx, cy, size / 2f - 5, Paint().apply {
        color = android.graphics.Color.parseColor("#2196F3"); isAntiAlias = true
    })
    canvas.drawCircle(cx, cy, 15f, Paint().apply {
        color = android.graphics.Color.WHITE; isAntiAlias = true
    })
    canvas.drawCircle(cx, cy, 7f, Paint().apply {
        color = android.graphics.Color.parseColor("#2196F3"); isAntiAlias = true
    })
    return BitmapDescriptorFactory.fromBitmap(bitmap)
}
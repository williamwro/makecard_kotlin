package br.com.makecard

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color as AndroidColor
import android.location.Location
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.appcompat.app.AlertDialog
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import br.com.makecard.ui.components.MakecardTopBar
import br.com.makecard.ui.components.rememberMakecardDrawablePainter
import br.com.makecard.ui.theme.MakecardBrandGreen
import br.com.makecard.ui.theme.MakecardDarkGreen
import br.com.makecard.ui.theme.MakecardTheme
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.MapView
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.gms.maps.model.PolylineOptions
import org.json.JSONException
import org.json.JSONObject
import java.text.NumberFormat

class MapsActivity : FragmentActivity() {

    var mMap: GoogleMap? = null
    var nomeC: String = ""
    var categoriaC: String = ""
    var latitudeC: String = ""
    var longitudeC: String = ""
    var latitudeD: Double = 0.0
    var longitudeD: Double = 0.0

    private lateinit var client: FusedLocationProviderClient
    var origem: LatLng? = null
    var destino: LatLng? = null

    private var distanciaState by mutableStateOf("0 Km")
    private var tempoState by mutableStateOf("0 min")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        nomeC = intent.getStringExtra("nome_c").orEmpty()
        categoriaC = intent.getStringExtra("categoria_c").orEmpty()
        latitudeC = intent.getStringExtra("latitude_c").orEmpty()
        longitudeC = intent.getStringExtra("longitude_c").orEmpty()

        client = LocationServices.getFusedLocationProviderClient(this)

        if (latitudeC.isNotBlank() && longitudeC.isNotBlank()) {
            latitudeD = latitudeC.toDoubleOrNull() ?: 0.0
            longitudeD = longitudeC.toDoubleOrNull() ?: 0.0
        } else {
            Toast.makeText(this, "Não tem coordenada.", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
            ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                MY_PERMISSIONS_REQUEST_READ_CONTACTS
            )
        }

        setContent {
            MakecardTheme {
                MapsScreen(
                    title = nomeC.ifBlank { "Localização" },
                    distancia = distanciaState,
                    tempo = tempoState,
                    onBackClick = { finish() },
                    onRotaClick = {
                        val orig = origem
                        val dest = destino
                        if (orig != null && dest != null) {
                            val url = getDirectionsUrl(orig, dest)
                            val queue = Volley.newRequestQueue(this@MapsActivity)
                            val stringRequest = StringRequest(
                                Request.Method.GET,
                                url,
                                { response ->
                                    Log.d("MapsActivity", "Response: $response")
                                    drawPath(response)
                                },
                                { _ -> }
                            )
                            queue.add(stringRequest)
                        } else {
                            Toast.makeText(
                                this@MapsActivity,
                                "Aguardando localização atual...",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    },
                    onSatelliteClick = { mMap?.mapType = GoogleMap.MAP_TYPE_SATELLITE },
                    onTerrainClick = { mMap?.mapType = GoogleMap.MAP_TYPE_TERRAIN },
                    onMapReady = { googleMap ->
                        setupMap(googleMap)
                        fetchLocation()
                    }
                )
            }
        }
    }

    private fun setupMap(googleMap: GoogleMap) {
        mMap = googleMap
        googleMap.mapType = GoogleMap.MAP_TYPE_NORMAL
        googleMap.uiSettings.isIndoorLevelPickerEnabled = true
        googleMap.isIndoorEnabled = true
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == MY_PERMISSIONS_REQUEST_READ_CONTACTS &&
            grantResults.isNotEmpty() &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED
        ) {
            fetchLocation()
        }
    }

    private fun fetchLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            if (ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.ACCESS_FINE_LOCATION)) {
                AlertDialog.Builder(this)
                    .setTitle("Requer permissão de localização")
                    .setMessage("Voce permite acesso de localização futura")
                    .setPositiveButton("OK") { _, _ ->
                        ActivityCompat.requestPermissions(
                            this,
                            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                            MY_PERMISSIONS_REQUEST_READ_CONTACTS
                        )
                    }
                    .setNegativeButton("Cancel") { dialog, _ -> dialog.dismiss() }
                    .create()
                    .show()
            } else {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                    MY_PERMISSIONS_REQUEST_READ_CONTACTS
                )
            }
            return
        }

        client.lastLocation.addOnSuccessListener(this) { location ->
            if (location != null) {
                val orig = LatLng(location.latitude, location.longitude)
                val dest = LatLng(latitudeD, longitudeD)
                origem = orig
                destino = dest

                val map = mMap ?: return@addOnSuccessListener
                map.addMarker(
                    MarkerOptions()
                        .position(orig)
                        .title("Estou aqui.")
                        .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN))
                )
                map.addMarker(
                    MarkerOptions()
                        .position(dest)
                        .snippet(categoriaC)
                        .title(nomeC)
                )

                map.moveCamera(CameraUpdateFactory.newLatLngZoom(dest, 15.2f))
                map.animateCamera(CameraUpdateFactory.newLatLngZoom(dest, 15.2f))

                if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                    ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                ) {
                    map.isMyLocationEnabled = true
                }

                map.uiSettings.apply {
                    isZoomControlsEnabled = true
                    isMapToolbarEnabled = true
                    isTiltGesturesEnabled = true
                    isCompassEnabled = true
                    isRotateGesturesEnabled = true
                }

                val result = FloatArray(1)
                val format = NumberFormat.getInstance().apply { maximumFractionDigits = 3 }
                Location.distanceBetween(location.latitude, location.longitude, latitudeD, longitudeD, result)
                distanciaState = "${format.format(result[0] / 1000)} Km"
            }
        }
    }

    private fun getDirectionsUrl(origin: LatLng, dest: LatLng): String {
        val strOrigin = "origin=${origin.latitude},${origin.longitude}"
        val strDest = "destination=${dest.latitude},${dest.longitude}"
        val mode = "mode=driving"
        val parameters = "$strOrigin&$strDest&$mode"
        return "https://maps.googleapis.com/maps/api/directions/json?$parameters&key=${BuildConfig.MAPS_API_KEY}"
    }

    private fun drawPath(result: String) {
        try {
            val json = JSONObject(result)
            val routes = json.getJSONArray("routes")
            val route = routes.getJSONObject(0)
            val poly = route.getJSONObject("overview_polyline")
            val polyline = poly.getString("points")
            val list = decodePoly(polyline)

            val legs = route.getJSONArray("legs")
            val leg = legs.getJSONObject(0)
            val duration = leg.getJSONObject("duration")
            val durationText = duration.getString("text")

            runOnUiThread { tempoState = durationText }

            mMap?.addPolyline(
                PolylineOptions()
                    .addAll(list)
                    .width(12f)
                    .color(AndroidColor.BLUE)
                    .geodesic(true)
            )
        } catch (e: JSONException) {
            e.printStackTrace()
        }
    }

    private fun decodePoly(encoded: String): List<LatLng> {
        val poly = ArrayList<LatLng>()
        var index = 0
        val len = encoded.length
        var lat = 0
        var lng = 0

        while (index < len) {
            var b: Int
            var shift = 0
            var result = 0
            do {
                b = encoded[index++].code - 63
                result = result or ((b and 0x1f) shl shift)
                shift += 5
            } while (b >= 0x20)
            val dlat = if ((result and 1) != 0) (result shr 1).inv() else result shr 1
            lat += dlat

            shift = 0
            result = 0
            do {
                b = encoded[index++].code - 63
                result = result or ((b and 0x1f) shl shift)
                shift += 5
            } while (b >= 0x20)
            val dlng = if ((result and 1) != 0) (result shr 1).inv() else result shr 1
            lng += dlng

            poly.add(LatLng(lat / 1E5, lng / 1E5))
        }
        return poly
    }

    companion object {
        private const val MY_PERMISSIONS_REQUEST_READ_CONTACTS = 1
    }
}

@Composable
fun MapsScreen(
    title: String,
    distancia: String,
    tempo: String,
    onBackClick: () -> Unit,
    onRotaClick: () -> Unit,
    onSatelliteClick: () -> Unit,
    onTerrainClick: () -> Unit,
    onMapReady: (GoogleMap) -> Unit,
    previewMode: Boolean = false
) {
    Scaffold(
        topBar = {
            MakecardTopBar(
                title = title,
                onBackClick = onBackClick
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Surface(tonalElevation = 2.dp) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = rememberMakecardDrawablePainter(id = R.drawable.ic_distance),
                                contentDescription = stringResource(R.string.icone_location2),
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = distancia, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = rememberMakecardDrawablePainter(id = R.drawable.ic_clock),
                                contentDescription = stringResource(R.string.icon_location),
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = tempo, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                    ) {
                        Button(
                            onClick = onRotaClick,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MakecardBrandGreen,
                                contentColor = Color.White
                            )
                        ) {
                            Text(text = stringResource(R.string.rota))
                        }
                        OutlinedButton(onClick = onSatelliteClick) {
                            Text(text = stringResource(R.string.sat), color = MakecardDarkGreen)
                        }
                        OutlinedButton(onClick = onTerrainClick) {
                            Text(text = stringResource(R.string.map), color = MakecardDarkGreen)
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                if (previewMode) {
                    Text(
                        text = "Google Maps Preview",
                        modifier = Modifier.align(Alignment.Center)
                    )
                } else {
                    ComposeMapView(
                        modifier = Modifier.fillMaxSize(),
                        onMapReady = onMapReady
                    )
                }
            }
        }
    }
}

@Composable
fun ComposeMapView(
    modifier: Modifier = Modifier,
    onMapReady: (GoogleMap) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val mapView = remember {
        MapView(context).apply {
            onCreate(null)
        }
    }

    DisposableEffect(lifecycleOwner, mapView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> mapView.onStart()
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                Lifecycle.Event.ON_STOP -> mapView.onStop()
                Lifecycle.Event.ON_DESTROY -> mapView.onDestroy()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapView.onDestroy()
        }
    }

    AndroidView(
        modifier = modifier,
        factory = {
            mapView.apply {
                getMapAsync { googleMap ->
                    onMapReady(googleMap)
                }
            }
        }
    )
}

@Preview(showBackground = true)
@Composable
fun MapsScreenPreview() {
    MakecardTheme {
        MapsScreen(
            title = "Supermercado Central",
            distancia = "2.4 Km",
            tempo = "7 min",
            onBackClick = {},
            onRotaClick = {},
            onSatelliteClick = {},
            onTerrainClick = {},
            onMapReady = {},
            previewMode = true
        )
    }
}

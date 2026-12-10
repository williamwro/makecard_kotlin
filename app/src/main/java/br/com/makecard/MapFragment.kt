package br.com.makecard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.Fragment
import br.com.makecard.ui.theme.MakecardTheme
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.MarkerOptions

class MapFragment : Fragment() {

    var latitudeC: String? = null
    var longitudeC: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let { bundle ->
            latitudeC = bundle.getString("latitude_c")
            longitudeC = bundle.getString("longitude_c")
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                MakecardTheme {
                    ComposeMapView(
                        modifier = Modifier.fillMaxSize(),
                        onMapReady = { googleMap ->
                            googleMap.setOnMapClickListener { latLng ->
                                val markerOptions = MarkerOptions()
                                    .position(latLng)
                                    .title("${latLng.latitude} KG ${latLng.longitude}")
                                googleMap.clear()
                                googleMap.uiSettings.isIndoorLevelPickerEnabled = true
                                googleMap.isIndoorEnabled = true
                                googleMap.mapType = GoogleMap.MAP_TYPE_NORMAL
                                googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, 20f))
                                googleMap.addMarker(markerOptions)
                            }
                        }
                    )
                }
            }
        }
    }

    protected fun displayReceivedData(message: String) {
        latitudeC = message
    }
}

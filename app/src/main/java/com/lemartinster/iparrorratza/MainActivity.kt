package com.lemartinster.iparrorratza

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.Bundle
import android.os.CancellationSignal
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lemartinster.iparrorratza.nav.Declinacion
import com.lemartinster.iparrorratza.sensor.CompassSensor
import com.lemartinster.iparrorratza.ui.AjustesCorreccion
import com.lemartinster.iparrorratza.ui.CompassScreen

class MainActivity : ComponentActivity() {

    private lateinit var brujula: CompassSensor

    /** dm calculada con el WMM; null hasta tener posición. */
    private var dmAutomatica by mutableStateOf<Double?>(null)

    private val pedirUbicacion = registerForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { concedido -> if (concedido) obtenerPosicion() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        brujula = CompassSensor(this)

        setContent {
            MaterialTheme(colorScheme = esquemaNautico) {
                val estado by brujula.estado.collectAsStateWithLifecycle()
                var usarManual by rememberSaveable { mutableStateOf(false) }
                var dmManual by rememberSaveable { mutableStateOf("") }
                var desvio by rememberSaveable { mutableStateOf("0") }

                Scaffold(modifier = Modifier.fillMaxSize(), containerColor = esquemaNautico.background) { padding ->
                    CompassScreen(
                        estado = estado,
                        ajustes = AjustesCorreccion(dmAutomatica, usarManual, dmManual, desvio),
                        onUsarDmManual = { usarManual = it },
                        onDmManual = { dmManual = it },
                        onDesvio = { desvio = it },
                        modifier = Modifier.padding(padding),
                    )
                }
            }
        }

        if (tienePermisoUbicacion()) {
            obtenerPosicion()
        } else {
            pedirUbicacion.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
        }
    }

    override fun onResume() {
        super.onResume()
        brujula.iniciar()
    }

    override fun onPause() {
        brujula.detener()
        super.onPause()
    }

    private fun tienePermisoUbicacion(): Boolean =
        ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED

    /**
     * La dm cambia muy despacio con la distancia, así que basta la ubicación
     * aproximada. Primero se usa la última conocida y luego se pide una nueva.
     */
    @SuppressLint("MissingPermission")
    private fun obtenerPosicion() {
        if (!tienePermisoUbicacion()) return
        val lm = getSystemService(Context.LOCATION_SERVICE) as LocationManager

        lm.getProviders(true)
            .mapNotNull { runCatching { lm.getLastKnownLocation(it) }.getOrNull() }
            .maxByOrNull { it.time }
            ?.let(::aplicarPosicion)

        val proveedor = when {
            lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER) -> LocationManager.NETWORK_PROVIDER
            lm.isProviderEnabled(LocationManager.GPS_PROVIDER) -> LocationManager.GPS_PROVIDER
            else -> return
        }
        LocationManagerCompat.getCurrentLocation(
            lm, proveedor, CancellationSignal(), ContextCompat.getMainExecutor(this),
        ) { loc -> loc?.let(::aplicarPosicion) }
    }

    private fun aplicarPosicion(loc: Location) {
        dmAutomatica = Declinacion.calcular(
            latitud = loc.latitude,
            longitud = loc.longitude,
            altitudMetros = if (loc.hasAltitude()) loc.altitude else 0.0,
        )
    }
}

private val esquemaNautico = darkColorScheme(
    primary = Color(0xFFF5B700),
    background = Color(0xFF0B1320),
    surface = Color(0xFF15202F),
    surfaceVariant = Color(0xFF1C2A3D),
    onBackground = Color(0xFFE8E6E1),
    onSurface = Color(0xFFE8E6E1),
)

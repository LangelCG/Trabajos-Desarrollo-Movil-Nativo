package com.example.practica14.presentation

import android.Manifest
import android.annotation.SuppressLint
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.practica14.ui.theme.practica14Theme
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.XYTileSource
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

/**
 * Práctica 14 - GPS y Mapas.
 *
 * Pantalla que:
 *  1. Solicita los permisos de ubicación en tiempo de ejecución
 *     (ACCESS_FINE_LOCATION / ACCESS_COARSE_LOCATION) con las APIs nativas.
 *  2. Obtiene las coordenadas actuales (FusedLocationProviderClient).
 *  3. Renderiza un mapa interactivo OpenStreetMap (osmdroid) con un
 *     marcador y la cámara centrada en la ubicación obtenida.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapaScreen(
    estado: EstadoMapa,
    onPermisoResultado: (Boolean) -> Unit,
    onActualizar: () -> Unit,
    onDescartarMensaje: () -> Unit,
) {
    val context = LocalContext.current

    // Lanzador del diálogo de permisos en tiempo de ejecución.
    val permisosLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { resultados ->
        val concedido = resultados[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            resultados[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        onPermisoResultado(concedido)
    }

    // La primera vez que entra a la pantalla se pregunta por el permiso.
    LaunchedEffect(Unit) {
        permisosLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION,
            )
        )
    }

    practica14Theme {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Práctica 14 - GPS y Mapas") },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    actions = {
                        IconButton(
                            onClick = onActualizar,
                            enabled = estado.permisoConcedido && !estado.cargando
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Actualizar ubicación",
                                tint = MaterialTheme.colorScheme.onPrimary,
                            )
                        }
                    },
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                // ---- Tarjeta de estado de la ubicación -------------------
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    elevation = CardDefaults.cardElevation(4.dp),
                ) {
                    when {
                        !estado.permisoConcedido -> EstadoSinPermiso(
                            onReintentar = {
                                permisosLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION,
                                    )
                                )
                            }
                        )

                        estado.cargando -> Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            CircularProgressIndicator(modifier = Modifier.height(22.dp))
                            Spacer(Modifier.padding(8.dp))
                            Text("Obteniendo ubicación GPS…")
                        }

                        estado.latitud != null && estado.longitud != null -> Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                            Spacer(Modifier.padding(4.dp))
                            Column {
                                Text(
                                    text = "Latitud: ${estado.latitud}",
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                                Text(
                                    text = "Longitud: ${estado.longitud}",
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                                val extra = buildList {
                                    estado.altitud?.let { add("Altitud: %.1f m".format(it)) }
                                    estado.precision?.let { add("Precisión: %.0f m".format(it)) }
                                }
                                if (extra.isNotEmpty()) {
                                    Text(
                                        text = extra.joinToString("  ·  "),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }

                        else -> Text(
                            text = "Sin ubicación aún.",
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                }

                // ---- Aviso de error / permiso denegado -------------------
                estado.mensaje?.let { mensaje ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                        ),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onErrorContainer,
                            )
                            Spacer(Modifier.padding(4.dp))
                            Text(
                                text = mensaje,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.weight(1f),
                            )
                            IconButton(onClick = onDescartarMensaje) {
                                Text("✕")
                            }
                        }
                    }
                    Spacer(Modifier.padding(4.dp))
                }

                // ---- Mapa interactivo con marcador ----------------------
                if (estado.permisoConcedido &&
                    estado.latitud != null && estado.longitud != null
                ) {
                    MapaConMarcador(
                        latitud = estado.latitud!!,
                        longitud = estado.longitud!!,
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = if (!estado.permisoConcedido)
                                "Concede el permiso de ubicación para mostrar el mapa."
                            else
                                "El mapa se mostrará al obtener la ubicación.",
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

/** Tarjeta que explica por qué se necesita el permiso y permite volver a pedirlo. */
@Composable
private fun EstadoSinPermiso(onReintentar: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            imageVector = Icons.Default.LocationOn,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
        )
        Spacer(Modifier.padding(4.dp))
        Text(
            text = "Se necesita tu ubicación para mostrarte el mapa con tu posición actual.",
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.padding(8.dp))
        Button(onClick = onReintentar) {
            Text("Conceder permiso de ubicación")
        }
    }
}

/**
 * Mapa OpenStreetMap (osmdroid) envuelto en AndroidView, con un marcador
 * fijado en las coordenadas capturadas y la cámara centrada en ellas.
 */
@SuppressLint("ClickableViewAccessibility") // osmdroid gestiona el propio táctil.
@Composable
private fun MapaConMarcador(latitud: Double, longitud: Double) {
    val geoPoint = remember(latitud, longitud) { GeoPoint(latitud, longitud) }

    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { ctx ->
            // Configuración de osmdroid (caché de teselas + user agent).
            // El servidor de OpenStreetMap exige un User-Agent identificable
            // (política de uso): sin él responde 403 "Access blocked".
            Configuration.getInstance().apply {
                load(
                    ctx.applicationContext,
                    ctx.getSharedPreferences("osmdroid", android.content.Context.MODE_PRIVATE)
                )
                userAgentValue =
                    "Practica14GPSMapas/1.0 (android; com.example.practica14)"
            }

            // Se envuelve el MapView en un FrameLayout con clip para que
            // osmdroid no pinte fuera de sus límites (evita que la tesela
            // se "desborde" sobre la tarjeta de la ubicación).
            val contenedor = android.widget.FrameLayout(ctx).apply {
                clipChildren = true
                clipToPadding = true
                addView(
                    MapView(ctx).apply {
                        // Mapa base OpenStreetMap servido por el mirror público
                        // tile.openstreetmap.de (mismo estilo OSM estándar, sin
                        // API key). El servidor oficial tile.openstreetmap.org
                        // devuelve 403 "Access blocked" por política de uso de
                        // sus servidores voluntarios, por lo que se usa este
                        // mirror equivalente.
                        setTileSource(
                            XYTileSource(
                                "OSM-de",
                                0, 19, 256, ".png",
                                arrayOf("https://tile.openstreetmap.de/"),
                            )
                        )
                        setMultiTouchControls(true)
                        zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
                        // Zoom inicial centrado en la ubicación obtenida.
                        controller.setZoom(17.0)
                        controller.setCenter(geoPoint)

                        val marcador = Marker(this).apply {
                            position = geoPoint
                            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                            title = "Mi ubicación"
                            snippet = "%.6f, %.6f".format(latitud, longitud)
                            // Icono por defecto del sistema (pin de ubicación).
                            icon = androidx.core.content.ContextCompat.getDrawable(
                                ctx, android.R.drawable.ic_menu_mylocation
                            )
                        }
                        overlays.add(marcador)
                    }
                )
            }
            contenedor
        },
        update = { contenedor ->
            val mapa = contenedor.getChildAt(0) as org.osmdroid.views.MapView
            // Si cambian las coordenadas se re-centra y se mueve el marcador.
            val marcador = mapa.overlays.filterIsInstance<Marker>().firstOrNull()
            marcador?.position = geoPoint
            marcador?.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
            mapa.controller.setCenter(geoPoint)
            mapa.invalidate()
        },
        onRelease = { contenedor ->
            (contenedor.getChildAt(0) as? MapView)?.onDetach()
        },
    )
}

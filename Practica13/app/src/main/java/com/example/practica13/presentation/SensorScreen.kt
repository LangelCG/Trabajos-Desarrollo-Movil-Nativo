package com.example.practica13.presentation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.practica13.data.EstadoSensor
import kotlinx.coroutines.delay

private val VerdeEje = Color(0xFF4CAF50)
private val RojoEje = Color(0xFFF44336)
private val AzulEje = Color(0xFF2196F3)
private val NaranjaShake = Color(0xFFFF9800)

/**
 * Pantalla principal de la Práctica 13:
 *  - Muestra en tiempo real los valores de los ejes X, Y y Z del acelerómetro
 *  - Muestra la fuerza vectorial calculada
 *  - Reacciona visualmente (fondo + mensaje flotante) al detectar una sacudida
 */
@Composable
fun SensorScreen(estado: EstadoSensor, sensorDisponible: Boolean) {

    // Fondo que cambia de color durante ~800 ms cuando se detecta la sacudida.
    // Se activa solo al incrementar el contador (evita que la UI se quede pegada
    // cuando llegan eventos nuevos sin sacudida).
    var shakeReciente by remember { mutableStateOf(false) }
    LaunchedEffect(estado.contadorShake) {
        if (estado.contadorShake > 0 && estado.sacudidaDetectada) {
            shakeReciente = true
            delay(800)
            shakeReciente = false
        }
    }

    val colorFondo by animateColorAsState(
        targetValue = if (shakeReciente) NaranjaShake else MaterialTheme.colorScheme.background,
        animationSpec = tween(250),
        label = "fondoShake"
    )

    // Animación de escala para el ícono al sacudir
    val transicion = rememberInfiniteTransition(label = "shakeAnim")
    val escala by transicion.animateFloat(
        initialValue = 1f,
        targetValue = if (shakeReciente) 1.4f else 1f,
        animationSpec = infiniteRepeatable(tween(200), RepeatMode.Reverse),
        label = "escalaIcono"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colorFondo)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Práctica 13 - Sensores",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Acelerómetro: Eje X, Y y Z",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (!sensorDisponible) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "⚠️ Este dispositivo no cuenta con acelerómetro.",
                        modifier = Modifier.padding(16.dp),
                        textAlign = TextAlign.Center
                    )
                }
                return
            }

            // Tarjeta resumen: fuerza vectorial + contador de sacudidas
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Fuerza vectorial",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Text(
                        text = String.format("%.2f m/s²", estado.fuerza),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            text = "Sacudidas detectadas: ${estado.contadorShake}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Tarjeta de cada eje
            EjeCard("Eje X", estado.ejeX, VerdeEje)
            Spacer(modifier = Modifier.height(10.dp))
            EjeCard("Eje Y", estado.ejeY, RojoEje)
            Spacer(modifier = Modifier.height(10.dp))
            EjeCard("Eje Z", estado.ejeZ, AzulEje)

            Spacer(modifier = Modifier.height(20.dp))

            // Indicador visual de sacudida
            Icon(
                imageVector = Icons.Default.FlashOn,
                contentDescription = "Estado de sacudida",
                tint = if (shakeReciente) Color.White else MaterialTheme.colorScheme.outline,
                modifier = Modifier
                    .size(64.dp)
                    .scale(escala)
            )
            Text(
                text = if (shakeReciente) "¡SACUDIDA DETECTADA!" else "Sacude el dispositivo para probar",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = if (shakeReciente) FontWeight.Bold else FontWeight.Normal,
                color = if (shakeReciente) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))
        }

        // Mensaje flotante (Snackbar) durante la sacudida
        if (shakeReciente) {
            Card(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(24.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF212121))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.FlashOn,
                        contentDescription = null,
                        tint = NaranjaShake
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        text = "¡Movimiento brusco detectado!",
                        color = Color.White,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
private fun EjeCard(nombre: String, valor: Float, color: Color) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Punto de color que identifica al eje
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .background(color, CircleShape)
                )
                Spacer(modifier = Modifier.size(10.dp))
                Text(
                    text = nombre,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = String.format("%.2f", valor),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                color = color
            )
        }
    }
}

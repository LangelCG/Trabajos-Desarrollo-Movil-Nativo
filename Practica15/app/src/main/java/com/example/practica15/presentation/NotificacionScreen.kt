package com.example.practica15.presentation

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@Composable
fun NotificacionScreen(viewModel: NotificacionViewModel) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val permisoLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) {
            viewModel.crearCanalNotificaciones(context)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = androidx.compose.material3.CardDefaults.cardElevation(2.dp)
        ) {
            androidx.compose.foundation.layout.Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Práctica 15 - Notificaciones",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = "Notificaciones Locales y Push (FCM)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                    if (context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) !=
                        PackageManager.PERMISSION_GRANTED
                    ) {
                        permisoLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        viewModel.crearCanalNotificaciones(context)
                    }
                } else {
                    viewModel.crearCanalNotificaciones(context)
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Crear canal de notificaciones")
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                viewModel.dispararNotificacionLocal(
                    context,
                    "Notificación Local",
                    "Esta es una notificación local de la Práctica 15"
                )
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Disparar notificación local")
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                val token = viewModel.obtenerTokenFCM()
                coroutineScope.launch {
                    // En una implementación real se enviaría el token al servidor FCM
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Obtener token FCM (simulado)")
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Token FCM: ${viewModel.obtenerTokenFCM()}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

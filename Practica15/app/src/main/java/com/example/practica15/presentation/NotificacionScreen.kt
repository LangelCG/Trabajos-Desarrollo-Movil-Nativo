package com.example.practica15.presentation

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@Composable
fun NotificacionScreen(viewModel: NotificacionViewModel) {
    val context = LocalContext.current
    var tokenFCM by remember { mutableStateOf("—") }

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
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Row(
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
                tokenFCM = viewModel.obtenerTokenFCM()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Obtener token FCM (simulado)")
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Token FCM: $tokenFCM",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

package com.upchiapas.kt_template.presentation.components

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

@Composable
fun NotificationPermissionRequester(
    onPermissionGranted: () -> Unit = {},
) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val context = LocalContext.current
        val activity = context as? ComponentActivity

        var showRationaleDialog by remember { mutableStateOf(false) }
        var showSettingsDialog by remember { mutableStateOf(false) }

        val launcher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission(),
        ) { isGranted ->
            if (isGranted) {
                onPermissionGranted()
            } else {
                val shouldShowRationale = activity != null &&
                    ActivityCompat.shouldShowRequestPermissionRationale(activity, Manifest.permission.POST_NOTIFICATIONS)

                if (shouldShowRationale) {
                    showRationaleDialog = true
                } else {
                    showSettingsDialog = true
                }
            }
        }

        LaunchedEffect(Unit) {
            val status = ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            if (status == PackageManager.PERMISSION_GRANTED) {
                onPermissionGranted()
            } else {
                val shouldShowRationale = activity != null &&
                    ActivityCompat.shouldShowRequestPermissionRationale(activity, Manifest.permission.POST_NOTIFICATIONS)
                if (shouldShowRationale) {
                    showRationaleDialog = true
                } else {
                    launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        }

        if (showRationaleDialog) {
            androidx.compose.material3.AlertDialog(
                onDismissRequest = { showRationaleDialog = false },
                title = { androidx.compose.material3.Text(text = "Permiso de Notificaciones") },
                text = {
                    androidx.compose.material3.Text(
                        text = "Para recibir alertas importantes sobre mascotas perdidas y avistamientos, necesitamos mostrar notificaciones.",
                    )
                },
                confirmButton = {
                    androidx.compose.material3.TextButton(
                        onClick = {
                            showRationaleDialog = false
                            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        },
                    ) {
                        androidx.compose.material3.Text(text = "Otorgar permiso")
                    }
                },
                dismissButton = {
                    androidx.compose.material3.TextButton(
                        onClick = { showRationaleDialog = false },
                    ) {
                        androidx.compose.material3.Text(text = "Cancelar")
                    }
                },
            )
        }

        if (showSettingsDialog) {
            androidx.compose.material3.AlertDialog(
                onDismissRequest = { showSettingsDialog = false },
                title = { androidx.compose.material3.Text(text = "Permiso denegado") },
                text = {
                    androidx.compose.material3.Text(
                        text = "Las notificaciones están deshabilitadas. Para activarlas, ve a la configuración de la aplicación.",
                    )
                },
                confirmButton = {
                    androidx.compose.material3.TextButton(
                        onClick = {
                            showSettingsDialog = false
                            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                data = Uri.fromParts("package", context.packageName, null)
                            }
                            context.startActivity(intent)
                        },
                    ) {
                        androidx.compose.material3.Text(text = "Abrir Ajustes")
                    }
                },
                dismissButton = {
                    androidx.compose.material3.TextButton(
                        onClick = { showSettingsDialog = false },
                    ) {
                        androidx.compose.material3.Text(text = "Cancelar")
                    }
                },
            )
        }
    } else {
        onPermissionGranted()
    }
}

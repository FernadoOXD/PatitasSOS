package com.upchiapas.kt_template.presentation.components

import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
fun PermissionHandler(
    permission: String,
    rationaleTitle: String = "Permiso requerido",
    rationaleMessage: String = "Esta función requiere permisos para operar adecuadamente.",
    permanentlyDeniedTitle: String = "Permiso denegado permanentemente",
    permanentlyDeniedMessage: String = "Por favor habilita el permiso en la configuración de la aplicación.",
    onPermissionGranted: () -> Unit,
    onPermissionDenied: (() -> Unit)? = null,
) {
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
                ActivityCompat.shouldShowRequestPermissionRationale(activity, permission)

            if (shouldShowRationale) {
                showRationaleDialog = true
            } else {
                showSettingsDialog = true
            }
            onPermissionDenied?.invoke()
        }
    }

    LaunchedEffect(permission) {
        val status = ContextCompat.checkSelfPermission(context, permission)
        if (status == PackageManager.PERMISSION_GRANTED) {
            onPermissionGranted()
        } else {
            val shouldShowRationale = activity != null &&
                ActivityCompat.shouldShowRequestPermissionRationale(activity, permission)
            if (shouldShowRationale) {
                showRationaleDialog = true
            } else {
                launcher.launch(permission)
            }
        }
    }

    if (showRationaleDialog) {
        AlertDialog(
            onDismissRequest = { showRationaleDialog = false },
            title = { Text(text = rationaleTitle) },
            text = { Text(text = rationaleMessage) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showRationaleDialog = false
                        launcher.launch(permission)
                    },
                ) {
                    Text(text = "Otorgar permiso")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showRationaleDialog = false
                        onPermissionDenied?.invoke()
                    },
                ) {
                    Text(text = "Cancelar")
                }
            },
        )
    }

    if (showSettingsDialog) {
        AlertDialog(
            onDismissRequest = { showSettingsDialog = false },
            title = { Text(text = permanentlyDeniedTitle) },
            text = { Text(text = permanentlyDeniedMessage) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSettingsDialog = false
                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                            data = Uri.fromParts("package", context.packageName, null)
                        }
                        context.startActivity(intent)
                    },
                ) {
                    Text(text = "Abrir Ajustes")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showSettingsDialog = false
                        onPermissionDenied?.invoke()
                    },
                ) {
                    Text(text = "Cancelar")
                }
            },
        )
    }
}

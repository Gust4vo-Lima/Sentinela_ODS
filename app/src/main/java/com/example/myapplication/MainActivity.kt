package com.example.myapplication

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.myapplication.data.local.AppDatabase
import com.example.myapplication.data.repository.OcorrenciaRepository
import com.example.myapplication.ui.screens.MapScreen
import com.example.myapplication.ui.screens.OcorrenciaScreen
import com.example.myapplication.ui.theme.MyApplicationTheme
import com.example.myapplication.ui.viewmodel.OcorrenciaViewModel
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val database = AppDatabase.getDatabase(this)
        val repository = OcorrenciaRepository(database.ocorrenciaDao())
        val viewModel = OcorrenciaViewModel(repository)

        setContent {
            MyApplicationTheme {
                var currentScreen by remember { mutableStateOf("map") }

                Scaffold(
                    bottomBar = {
                        NavigationBar {
                            NavigationBarItem(
                                selected = currentScreen == "map",
                                onClick = { currentScreen = "map" },
                                icon = { Icon(Icons.Default.LocationOn, contentDescription = "Mapa") },
                                label = { Text("Mapa") }
                            )
                            NavigationBarItem(
                                selected = currentScreen == "form",
                                onClick = { currentScreen = "form" },
                                icon = { Icon(Icons.Default.Add, contentDescription = "Nova") },
                                label = { Text("Denúncia") }
                            )
                        }
                    }
                ) { padding ->
                    Box(modifier = Modifier.padding(padding)) {
                        when (currentScreen) {
                            "map" -> MapScreen(viewModel)
                            "form" -> {
                                var imageUri by remember { mutableStateOf<Uri?>(null) }
                                var tempUri by remember { mutableStateOf<Uri?>(null) }
                                
                                // Mock coordinates
                                val latitude = -23.5505 
                                val longitude = -46.6333

                                val cameraLauncher = rememberLauncherForActivityResult(
                                    contract = ActivityResultContracts.TakePicture(),
                                    onResult = { success ->
                                        if (success) imageUri = tempUri
                                    }
                                )

                                val permissionLauncher = rememberLauncherForActivityResult(
                                    contract = ActivityResultContracts.RequestMultiplePermissions(),
                                    onResult = { permissions ->
                                        val cameraGranted = permissions[Manifest.permission.CAMERA] ?: false
                                        if (cameraGranted) {
                                            val uri = createImageUri(this@MainActivity)
                                            tempUri = uri
                                            cameraLauncher.launch(uri)
                                        }
                                    }
                                )

                                OcorrenciaScreen(
                                    viewModel = viewModel,
                                    imageUri = imageUri,
                                    onCaptureImage = {
                                        val permissions = arrayOf(
                                            Manifest.permission.CAMERA,
                                            Manifest.permission.ACCESS_FINE_LOCATION
                                        )
                                        if (permissions.all { ContextCompat.checkSelfPermission(this@MainActivity, it) == PackageManager.PERMISSION_GRANTED }) {
                                            val uri = createImageUri(this@MainActivity)
                                            tempUri = uri
                                            cameraLauncher.launch(uri)
                                        } else {
                                            permissionLauncher.launch(permissions)
                                        }
                                    },
                                    latitude = latitude,
                                    longitude = longitude
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    private fun createImageUri(context: Context): Uri {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val storageDir = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES)
        val file = File.createTempFile("JPEG_${timeStamp}_", ".jpg", storageDir)
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
    }
}

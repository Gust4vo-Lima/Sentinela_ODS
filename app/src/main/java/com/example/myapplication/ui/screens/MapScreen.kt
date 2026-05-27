package com.example.myapplication.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.myapplication.model.Ocorrencia
import com.example.myapplication.ui.viewmodel.OcorrenciaViewModel
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import com.google.android.gms.maps.model.TileProvider
import com.google.maps.android.heatmaps.Gradient
import com.google.maps.android.heatmaps.HeatmapTileProvider
import android.graphics.Color as AndroidColor
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@SuppressLint("MissingPermission")
@Composable
fun MapScreen(viewModel: OcorrenciaViewModel) {
    val context = LocalContext.current
    val ocorrencias by viewModel.allOcorrencias.collectAsState()
    var showHeatmap by remember { mutableStateOf(false) }
    var showManagementSheet by remember { mutableStateOf(false) }
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedLatLng by remember { mutableStateOf<LatLng?>(null) }
    
    val heatmapPoints = remember(ocorrencias) {
        ocorrencias.map { LatLng(it.latitude, it.longitude) }
    }
    
    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            hasLocationPermission = isGranted
        }
    )

    LaunchedEffect(Unit) {
        if (!hasLocationPermission) {
            launcher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    val saoPaulo = LatLng(-23.5505, -46.6333)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(saoPaulo, 12f)
    }

    val heatmapTileProvider = remember(heatmapPoints) {
        if (heatmapPoints.isNotEmpty()) {
            HeatmapTileProvider.Builder()
                .data(heatmapPoints)
                .gradient(
                    Gradient(
                        intArrayOf(AndroidColor.GREEN, AndroidColor.YELLOW, AndroidColor.RED),
                        floatArrayOf(0.2f, 0.5f, 1.0f)
                    )
                )
                .radius(50)
                .build()
        } else null
    }

    Box(modifier = Modifier.fillMaxSize()) {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
            properties = MapProperties(isMyLocationEnabled = hasLocationPermission),
            uiSettings = MapUiSettings(myLocationButtonEnabled = false),
            onMapLongClick = { latLng ->
                selectedLatLng = latLng
                showAddDialog = true
            }
        ) {
            if (showHeatmap && heatmapTileProvider != null) {
                TileOverlay(tileProvider = heatmapTileProvider)
            } else {
                ocorrencias.forEach { ocorrencia ->
                    Marker(
                        state = MarkerState(position = LatLng(ocorrencia.latitude, ocorrencia.longitude)),
                        title = ocorrencia.titulo,
                        snippet = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date(ocorrencia.dataHora))
                    )
                }
            }
        }

        // Botões no canto inferior esquerdo
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FloatingActionButton(
                onClick = { showHeatmap = !showHeatmap },
                containerColor = if (showHeatmap) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.primaryContainer
            ) {
                Icon(Icons.Default.Layers, contentDescription = "Alternar Mapa de Calor")
            }

            FloatingActionButton(
                onClick = { 
                    viewModel.popularDadosMock(
                        cameraPositionState.position.target.latitude,
                        cameraPositionState.position.target.longitude
                    )
                },
                containerColor = MaterialTheme.colorScheme.secondaryContainer
            ) {
                Icon(Icons.Default.AutoAwesome, contentDescription = "Popular com Dados")
            }
        }

        // Botões no canto superior direito (para não obstruir o zoom do Google Maps)
        Column(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 64.dp, end = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FloatingActionButton(
                onClick = { showManagementSheet = true },
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.size(48.dp) // Um pouco menor para o topo
            ) {
                Icon(Icons.Default.List, contentDescription = "Gerenciar Denúncias")
            }

            FloatingActionButton(
                onClick = {
                    cameraPositionState.position = CameraPosition.fromLatLngZoom(saoPaulo, 15f)
                },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(Icons.Default.MyLocation, contentDescription = "Minha Localização")
            }
        }
    }

    if (showManagementSheet) {
        ModalBottomSheet(
            onDismissRequest = { showManagementSheet = false }
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "Gerenciar Denúncias",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
                LazyColumn(modifier = Modifier.fillMaxWidth().fillMaxHeight(0.6f)) {
                    items(ocorrencias) { ocorrencia ->
                        ListItem(
                            headlineContent = { Text(ocorrencia.titulo) },
                            supportingContent = { Text(ocorrencia.descricao) },
                            trailingContent = {
                                IconButton(onClick = { viewModel.deletarOcorrencia(ocorrencia) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Excluir", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog && selectedLatLng != null) {
        var titulo by remember { mutableStateOf("") }
        var descricao by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Nova Denúncia") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Local: ${String.format("%.4f", selectedLatLng?.latitude)}, ${String.format("%.4f", selectedLatLng?.longitude)}")
                    TextField(value = titulo, onValueChange = { titulo = it }, label = { Text("Título") }, modifier = Modifier.fillMaxWidth())
                    TextField(value = descricao, onValueChange = { descricao = it }, label = { Text("Descrição") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.salvarOcorrencia(titulo, descricao, null, selectedLatLng!!.latitude, selectedLatLng!!.longitude)
                    showAddDialog = false
                    titulo = ""
                    descricao = ""
                }) {
                    Text("Salvar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

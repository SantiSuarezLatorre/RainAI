package com.rainai.app.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.rainai.app.screens.components.GraficoConsumo
import com.rainai.app.screens.components.MapaJardin
import com.rainai.app.screens.components.ZonaCard
import com.rainai.app.viewmodel.HomeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    onCrearZona: (String) -> Unit = {},
    homeViewModel: HomeViewModel = viewModel()
) {
    val jardines by homeViewModel.jardines.collectAsState()
    val zonas by homeViewModel.zonas.collectAsState()
    val jardinSeleccionado by homeViewModel.jardinSeleccionado.collectAsState()
    val isLoading by homeViewModel.isLoading.collectAsState()

    val riegoActivado by homeViewModel.riegoActivado.collectAsState()

    LaunchedEffect(riegoActivado) {
        if (riegoActivado) {
            kotlinx.coroutines.delay(2000)
            homeViewModel.resetRiegoActivado()
        }
    }

    LaunchedEffect(Unit) {
        homeViewModel.cargarJardines()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = jardinSeleccionado?.nombre ?: "RainAI",
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                actions = {
                    IconButton(onClick = { homeViewModel.cargarJardines() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Recargar")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { paddingValues ->
        if (isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                item {
                    // Selector de jardín si hay más de uno
                    if (jardines.size > 1) {
                        ScrollableTabRow(
                            selectedTabIndex = jardines.indexOf(jardinSeleccionado)
                        ) {
                            jardines.forEach { jardin ->
                                Tab(
                                    selected = jardin == jardinSeleccionado,
                                    onClick = { homeViewModel.seleccionarJardin(jardin) },
                                    text = { Text(jardin.nombre) }
                                )
                            }
                        }
                    }
                }

                item {
                    // Mapa del jardín
                    if (zonas.isNotEmpty()) {
                        MapaJardin(zonas = zonas)
                    }
                }
                item {
                    GraficoConsumo()
                }

                item {
                    // Título sección zonas
                    Text(
                        text = "Humedad en las zonas",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }

                // Tarjetas de zonas
                items(zonas) { zona ->
                    ZonaCard(zona = zona)
                }

                item {
                    Spacer(modifier = Modifier.height(16.dp))

                    // Botones de acción
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = {
                                zonas.firstOrNull()?.let { zona ->
                                    homeViewModel.activarRiegoManual(zona.id)
                                }
                            },
                            modifier = Modifier.weight(1f),
                            colors = if (riegoActivado) ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            ) else ButtonDefaults.buttonColors()
                        ) {
                            if (riegoActivado) {
                                Text("✓ Riego activado")
                            } else {
                                Text("Riego manual")
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                zonas.firstOrNull()?.let { zona ->
                                    navController.navigate("horarios/${zona.id}/${zona.nombre}/${zona.humedadActual}")
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Horarios")
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }

                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = {
                            jardinSeleccionado?.let { jardin ->
                                onCrearZona(jardin.id)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Text("+ Añadir zona")
                    }
                }
            }
        }
    }
}
package com.rainai.app.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rainai.app.model.Zona
import com.rainai.app.viewmodel.HorariosViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HorariosScreen(
    zona: Zona,
    onBack: () -> Unit,
    horariosViewModel: HorariosViewModel = viewModel()
) {
    val horarios by horariosViewModel.horarios.collectAsState()
    val isLoading by horariosViewModel.isLoading.collectAsState()
    val guardado by horariosViewModel.guardado.collectAsState()

    var hora by remember { mutableStateOf("08:00") }
    var duracion by remember { mutableStateOf("30") }
    var diasSeleccionados by remember { mutableStateOf(setOf<String>()) }

    val diasSemana = listOf("lunes", "martes", "miércoles", "jueves", "viernes", "sábado", "domingo")

    LaunchedEffect(Unit) {
        horariosViewModel.cargarHorarios(zona.id)
    }

    LaunchedEffect(guardado) {
        if (guardado) {
            hora = "08:00"
            duracion = "30"
            diasSeleccionados = emptySet()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Horarios — ${zona.nombre}") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            item {
                // Formulario nuevo horario
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Nuevo horario",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = hora,
                            onValueChange = { hora = it },
                            label = { Text("Hora (HH:MM)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = duracion,
                            onValueChange = { duracion = it },
                            label = { Text("Duración (minutos)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "Días de la semana",
                            style = MaterialTheme.typography.bodyMedium
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Chips de días
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            diasSemana.take(4).forEach { dia ->
                                FilterChip(
                                    selected = dia in diasSeleccionados,
                                    onClick = {
                                        diasSeleccionados = if (dia in diasSeleccionados)
                                            diasSeleccionados - dia
                                        else
                                            diasSeleccionados + dia
                                    },
                                    label = { Text(dia.take(3)) }
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            diasSemana.drop(4).forEach { dia ->
                                FilterChip(
                                    selected = dia in diasSeleccionados,
                                    onClick = {
                                        diasSeleccionados = if (dia in diasSeleccionados)
                                            diasSeleccionados - dia
                                        else
                                            diasSeleccionados + dia
                                    },
                                    label = { Text(dia.take(3)) }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = {
                                horariosViewModel.guardarHorario(
                                    zonaId = zona.id,
                                    hora = hora,
                                    diasSemana = diasSeleccionados.joinToString(","),
                                    duracionMinutos = duracion.toIntOrNull() ?: 30
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !isLoading && diasSeleccionados.isNotEmpty()
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text("Guardar horario")
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Horarios guardados",
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(modifier = Modifier.height(8.dp))
            }

            if (horarios.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No hay horarios configurados",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            items(horarios) { horario ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = horario.hora,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "${horario.diasSemana} · ${horario.duracionMinutos} min",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = {
                                horariosViewModel.eliminarHorario(horario.id, zona.id)
                            }
                        ) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Eliminar",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }
}
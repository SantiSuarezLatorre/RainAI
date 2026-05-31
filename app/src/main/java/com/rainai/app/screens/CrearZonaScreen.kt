package com.rainai.app.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rainai.app.viewmodel.HomeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CrearZonaScreen(
    jardinId: String,
    onBack: () -> Unit,
    onZonaCreada: () -> Unit,
    homeViewModel: HomeViewModel = viewModel()
) {
    var nombre by remember { mutableStateOf("") }
    val isLoading by homeViewModel.isLoading.collectAsState()
    val zonaCreada by homeViewModel.zonaCreada.collectAsState()

    LaunchedEffect(zonaCreada) {
        if (zonaCreada) {
            homeViewModel.resetZonaCreada()
            onZonaCreada()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Nueva zona") },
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre de la zona") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    homeViewModel.crearZona(jardinId, nombre)
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading && nombre.isNotBlank()
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Crear zona")
                }
            }
        }
    }
}
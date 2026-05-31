package com.rainai.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rainai.app.SupabaseClient
import com.rainai.app.model.Jardin
import com.rainai.app.model.Zona
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

//Añado esto porque me el mapOf no funciona bien con la serializacin de Supabase
@kotlinx.serialization.Serializable
data class RiegoInsert(
    @kotlinx.serialization.SerialName("zona_id") val zonaId: String,
    @kotlinx.serialization.SerialName("usuario_id") val usuarioId: String,
    val modo: String
)

@kotlinx.serialization.Serializable
data class ZonaInsert(
    val nombre: String,
    @kotlinx.serialization.SerialName("jardin_id") val jardinId: String,
    @kotlinx.serialization.SerialName("humedad_actual") val humedadActual: Int = 0,
    val activa: Boolean = true
)

class HomeViewModel : ViewModel() {

    private val _jardines = MutableStateFlow<List<Jardin>>(emptyList())
    val jardines: StateFlow<List<Jardin>> = _jardines

    private val _zonas = MutableStateFlow<List<Zona>>(emptyList())
    val zonas: StateFlow<List<Zona>> = _zonas

    private val _jardinSeleccionado = MutableStateFlow<Jardin?>(null)
    val jardinSeleccionado: StateFlow<Jardin?> = _jardinSeleccionado

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _riegoActivado = MutableStateFlow(false)
    val riegoActivado: StateFlow<Boolean> = _riegoActivado

    private val _zonaCreada = MutableStateFlow(false)
    val zonaCreada: StateFlow<Boolean> = _zonaCreada

    init {
        cargarJardines()
    }

    fun cargarJardines() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val result = SupabaseClient.client
                    .from("jardines")
                    .select()
                    .decodeList<Jardin>()
                _jardines.value = result
                if (result.isNotEmpty()) {
                    seleccionarJardin(result.first())
                }
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun seleccionarJardin(jardin: Jardin) {
        _jardinSeleccionado.value = jardin
        cargarZonas(jardin.id)
    }

    private fun cargarZonas(jardinId: String) {
        viewModelScope.launch {
            try {
                val result = SupabaseClient.client
                    .from("zonas")
                    .select {
                        filter {
                            eq("jardin_id", jardinId)
                        }
                    }
                    .decodeList<Zona>()
                _zonas.value = result
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }

    fun activarRiegoManual(zonaId: String) {
        viewModelScope.launch {
            android.util.Log.e("RAINAI", "Botón pulsado, zonaId: $zonaId")
            val usuarioId = SupabaseClient.client.auth.currentUserOrNull()?.id
            android.util.Log.e("RAINAI", "usuarioId: $usuarioId")
            if (usuarioId == null) {
                android.util.Log.e("RAINAI", "usuarioId es null, saliendo")
                return@launch
            }
            try {
                SupabaseClient.client
                    .from("riegos")
                    .insert(RiegoInsert(
                        zonaId = zonaId,
                        usuarioId = usuarioId,
                        modo = "manual"
                    ))
                android.util.Log.e("RAINAI", "Riego insertado correctamente" )
                _riegoActivado.value = true
            } catch (e: Exception) {
                android.util.Log.e("RAINAI", "Error: ${e.message}")
            }
        }
    }

    fun resetRiegoActivado() {
        _riegoActivado.value = false
    }

    fun crearZona(jardinId: String, nombre: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                SupabaseClient.client
                    .from("zonas")
                    .insert(ZonaInsert(
                        nombre = nombre,
                        jardinId = jardinId
                    ))
                _zonaCreada.value = true
                cargarZonas(jardinId)
            } catch (e: Exception) {
                android.util.Log.e("RAINAI", "Error crear zona: ${e.message}")
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun resetZonaCreada() {
        _zonaCreada.value = false
    }
}
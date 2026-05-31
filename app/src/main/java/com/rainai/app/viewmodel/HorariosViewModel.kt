package com.rainai.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rainai.app.SupabaseClient
import com.rainai.app.model.Horario
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

//Añado esto porque me el mapOf no funciona bien con la serializacin de Supabase
@kotlinx.serialization.Serializable
data class HorarioInsert(
    @kotlinx.serialization.SerialName("zona_id") val zonaId: String,
    val hora: String,
    @kotlinx.serialization.SerialName("dias_semana") val diasSemana: String,
    @kotlinx.serialization.SerialName("duracion_minutos") val duracionMinutos: Int,
    val activo: Boolean
)

class HorariosViewModel : ViewModel() {

    private val _horarios = MutableStateFlow<List<Horario>>(emptyList())
    val horarios: StateFlow<List<Horario>> = _horarios

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _guardado = MutableStateFlow(false)
    val guardado: StateFlow<Boolean> = _guardado

    fun cargarHorarios(zonaId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val result = SupabaseClient.client
                    .from("horarios")
                    .select {
                        filter { eq("zona_id", zonaId) }
                    }
                    .decodeList<Horario>()
                _horarios.value = result
            } catch (e: Exception) {
                // ignorar
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun guardarHorario(
        zonaId: String,
        hora: String,
        diasSemana: String,
        duracionMinutos: Int
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                SupabaseClient.client
                    .from("horarios")
                    .insert(HorarioInsert(
                        zonaId = zonaId,
                        hora = hora,
                        diasSemana = diasSemana,
                        duracionMinutos = duracionMinutos,
                        activo = true
                    ))
                _guardado.value = true
                cargarHorarios(zonaId)
            } catch (e: Exception) {
                android.util.Log.e("RAINAI", "Error guardar horario: ${e.message}")
                android.util.Log.e("RAINAI", "Causa: ${e.cause}")
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun eliminarHorario(horarioId: String, zonaId: String) {
        viewModelScope.launch {
            try {
                SupabaseClient.client
                    .from("horarios")
                    .delete {
                        filter { eq("id", horarioId) }
                    }
                cargarHorarios(zonaId)
            } catch (e: Exception) {
                // ignorar
            }
        }
    }
}
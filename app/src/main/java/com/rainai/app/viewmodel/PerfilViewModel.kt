package com.rainai.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rainai.app.SupabaseClient
import com.rainai.app.model.Jardin
import com.rainai.app.model.Usuario
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

@kotlinx.serialization.Serializable
data class JardinInsert(
    val nombre: String,
    val descripcion: String?,
    @kotlinx.serialization.SerialName("usuario_id") val usuarioId: String
)

class PerfilViewModel : ViewModel() {

    private val _usuario = MutableStateFlow<Usuario?>(null)
    val usuario: StateFlow<Usuario?> = _usuario

    private val _jardines = MutableStateFlow<List<Jardin>>(emptyList())
    val jardines: StateFlow<List<Jardin>> = _jardines

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _cuentaEliminada = MutableStateFlow(false)
    val cuentaEliminada: StateFlow<Boolean> = _cuentaEliminada

    private val _jardinCreado = MutableStateFlow(false)
    val jardinCreado: StateFlow<Boolean> = _jardinCreado

    init {
        cargarPerfil()
    }

    fun cargarPerfil() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val uid = SupabaseClient.client.auth.currentUserOrNull()?.id ?: return@launch

                val usuario = SupabaseClient.client
                    .from("usuarios")
                    .select {
                        filter { eq("id", uid) }
                    }
                    .decodeSingle<Usuario>()
                _usuario.value = usuario

                val jardines = SupabaseClient.client
                    .from("jardines")
                    .select {
                        filter { eq("usuario_id", uid) }
                    }
                    .decodeList<Jardin>()
                _jardines.value = jardines

            } catch (e: Exception) {
                // ignorar
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun cerrarSesion() {
        viewModelScope.launch {
            try {
                SupabaseClient.client.auth.signOut()
                _cuentaEliminada.value = true
            } catch (e: Exception) {
                // ignorar
            }
        }
    }

    fun crearJardin(nombre: String, descripcion: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val uid = SupabaseClient.client.auth.currentUserOrNull()?.id ?: return@launch
                SupabaseClient.client
                    .from("jardines")
                    .insert(JardinInsert(
                        nombre = nombre,
                        descripcion = descripcion.ifBlank { null },
                        usuarioId = uid
                    ))
                _jardinCreado.value = true
                cargarPerfil()
            } catch (e: Exception) {
                android.util.Log.e("RAINAI", "Error crear jardín: ${e.message}")
                android.util.Log.e("RAINAI", "Causa: ${e.cause}")
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun resetJardinCreado() {
        _jardinCreado.value = false
    }

    fun eliminarJardin(jardinId: String) {
        viewModelScope.launch {
            try {
                SupabaseClient.client
                    .from("jardines")
                    .delete {
                        filter { eq("id", jardinId) }
                    }
                cargarPerfil()
            } catch (e: Exception) {
                android.util.Log.e("RAINAI", "Error eliminar jardín: ${e.message}")
            }
        }
    }
}
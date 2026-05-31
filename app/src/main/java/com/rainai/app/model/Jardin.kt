package com.rainai.app.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Jardin(
    val id: String = "",
    val nombre: String = "",
    val descripcion: String? = null,
    @SerialName("usuario_id")
    val usuarioId: String = ""
)
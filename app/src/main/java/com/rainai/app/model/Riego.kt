package com.rainai.app.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Riego(
    val id: String = "",
    @SerialName("zona_id")
    val zonaId: String = "",
    @SerialName("usuario_id")
    val usuarioId: String = "",
    val modo: String = "",
    val inicio: String = "",
    val fin: String? = null,
    @SerialName("duracion_minutos")
    val duracionMinutos: Int? = null
)
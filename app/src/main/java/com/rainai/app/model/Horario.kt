package com.rainai.app.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Horario(
    val id: String = "",
    @SerialName("zona_id")
    val zonaId: String = "",
    val hora: String = "",
    @SerialName("dias_semana")
    val diasSemana: String = "",
    @SerialName("duracion_minutos")
    val duracionMinutos: Int = 0,
    val activo: Boolean = true
)
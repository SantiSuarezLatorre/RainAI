package com.rainai.app.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Zona(
    val id: String = "",
    val nombre: String = "",
    @SerialName("jardin_id")
    val jardinId: String = "",
    @SerialName("humedad_actual")
    val humedadActual: Int = 0,
    val activa: Boolean = true
)
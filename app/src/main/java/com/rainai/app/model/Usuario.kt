package com.rainai.app.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Usuario(
    val id: String = "",
    val nombre: String = "",
    val email: String = "",
    @SerialName("created_at")
    val createdAt: String = ""
)
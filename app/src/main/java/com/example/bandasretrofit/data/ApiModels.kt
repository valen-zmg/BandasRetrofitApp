package com.example.bandasretrofit.data

data class BandaDTO(
    val id: Long,
    val nombre: String,
    val descripcion: String?,
    val genero: String,
    val origen: String?
)

data class ArtistaDTO(
    val id: Long,
    val nombre: String,
    val acerca_de: String?,
    val rol: String,
    val edad: Int?,
    val nacionalidad: String?,
    val banda_id: Long,
    val banda: BandaDTO?
)

data class BandaRequest(
    val nombre: String,
    val descripcion: String? = null,
    val genero: String,
    val origen: String? = null
)

data class ArtistaRequest(
    val nombre: String,
    val acerca_de: String? = null,
    val rol: String,
    val edad: Int? = null,
    val nacionalidad: String? = null,
    val banda_id: Long
)
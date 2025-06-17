package edu.ucne.registrotecnicosap2.Data.Remote.Dto

import com.squareup.moshi.Json

data class SuplidorDto (
    @Json(name = "suplidorid") // si en el JSON es "nombre" en minúsculas
    val suplidorId: Int? = null,
    @Json(name = "nombre") // si en el JSON es "nombre" en minúsculas
    val Nombre: String,
    @Json(name = "precio") // si en el JSON es "nombre" en minúsculas
    val precio: Double,
)
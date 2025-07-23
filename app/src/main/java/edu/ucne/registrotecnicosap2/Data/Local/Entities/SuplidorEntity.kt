package edu.ucne.registrotecnicosap2.Data.Local.Entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import edu.ucne.registrotecnicosap2.Data.Remote.Dto.SuplidorDto

@Entity(tableName = "Suplidores")
data class SuplidorEntity (
    @PrimaryKey
    val suplidorId: Int? = null,
    val Nombre: String,
    val precio: Double,
)

fun SuplidorDto.toEntity() = SuplidorEntity (
    suplidorId,
    nombre,
    precio
)

package edu.ucne.registrotecnicosap2.presentation.Suplidor

import edu.ucne.registrotecnicosap2.Data.Remote.Dto.SuplidorDto

data class SuplidoresUiState (
    val suplidoresId: Int? = null,
    val nombre: String = "",
    val errorDescripcion: String? = null,
    val errorMessage: String? = null,
    val precio: Double = 0.0,
    val errorPrecio: String? = null,
    val isLoading: Boolean = false,
    val suplidores: List<SuplidorDto> = emptyList(),

)
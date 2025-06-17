package edu.ucne.registrotecnicosap2.presentation.Suplidor

sealed interface SuplidorEvent {
    data class SuplidorIdChange(val suplidorId: Int): SuplidorEvent
    data class NombreChange(val nombre: String): SuplidorEvent
    data class PrecioChange(val precio: Double) : SuplidorEvent

    data object PostSuplidor: SuplidorEvent
    data object GetSuplidor: SuplidorEvent
    data object Nuevo: SuplidorEvent
}
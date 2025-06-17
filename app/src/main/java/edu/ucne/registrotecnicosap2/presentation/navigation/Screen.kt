package edu.ucne.registrotecnicosap2.presentation.navigation

import kotlinx.serialization.Serializable

@Serializable
sealed class Screen{
    @Serializable
    data object Home: Screen()
    @Serializable
    data object TecnicoList : Screen()
    @Serializable
    data class Tecnico (val tecnicoId: Int?) : Screen()
    @Serializable
    data object PrioridadList: Screen()
    @Serializable
    data class Prioridad(val prioridad: Int?): Screen()
    @Serializable
    data object TicketList : Screen()
    @Serializable
    data class  Ticket (val ticketId: Int?) : Screen()
    @Serializable
    data class  Mensaje (val ticketId: Int?, val ticketAsunto: String) : Screen()
    @Serializable
    data object SuplidorList : Screen()
    @Serializable
    data class  Suplidor (val suplidorId:  Int?) : Screen()
}
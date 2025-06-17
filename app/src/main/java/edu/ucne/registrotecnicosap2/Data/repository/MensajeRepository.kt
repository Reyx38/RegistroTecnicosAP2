package edu.ucne.registrotecnicosap2.Data.repository

import edu.ucne.registrotecnicosap2.Data.Local.Dao.MensajeDao
import edu.ucne.registrotecnicosap2.Data.Local.Entities.MensajeEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MensajeRepository @Inject constructor(
    private var dao: MensajeDao
) {
    suspend fun save(mensaje: MensajeEntity) = dao.save(mensaje)
    suspend fun find(id: Int?): MensajeEntity? = dao.find(id)
    suspend fun delete(mensaje: MensajeEntity) = dao.delete(mensaje)
    fun getAll(): Flow<List<MensajeEntity?>> = dao.getAll()
    fun getMensajesByTicketId(ticketId: Int): Flow<List<MensajeEntity>> = dao.getMensajesByTicketId(ticketId)
}
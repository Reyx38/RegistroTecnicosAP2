package edu.ucne.registrotecnicosap2.Data.Local.Dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Upsert
import edu.ucne.registrotecnicosap2.Data.Local.Entities.TicketEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TicketDao {
    @Upsert
    suspend fun save(ticket: TicketEntity)
    @Query(
        """
        SELECT * 
        FROM Tickets 
        WHERE ticketId=:id  
        LIMIT 1
        """
    )
    suspend fun find(id: Int?): TicketEntity?
    @Delete
    suspend fun delete(ticket: TicketEntity)
    @Query("""Select * from Tickets""")
    fun getAll(): Flow<List<TicketEntity?>>
}
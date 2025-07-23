package edu.ucne.registrotecnicosap2.Data.Local.Dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Upsert
import edu.ucne.registrotecnicosap2.Data.Local.Entities.PrioridadEntity
import edu.ucne.registrotecnicosap2.Data.Local.Entities.SuplidorEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SuplidorDao {
    @Upsert
    suspend fun save(suplidores: List<SuplidorEntity>)
}
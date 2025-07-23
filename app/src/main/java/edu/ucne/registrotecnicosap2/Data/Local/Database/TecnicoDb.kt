package edu.ucne.registrotecnicosap2.Data.Local.Database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import edu.ucne.registrotecnicosap2.Data.Local.Dao.MensajeDao
import edu.ucne.registrotecnicosap2.Data.Local.Dao.PrioridadDao
import edu.ucne.registrotecnicosap2.Data.Local.Dao.TecnicoDao
import edu.ucne.registrotecnicosap2.Data.Local.Dao.TicketDao
import edu.ucne.registrotecnicosap2.Data.Local.Dao.SuplidorDao
import edu.ucne.registrotecnicosap2.Data.Local.Entities.MensajeEntity
import edu.ucne.registrotecnicosap2.Data.Local.Entities.PrioridadEntity
import edu.ucne.registrotecnicosap2.Data.Local.Entities.SuplidorEntity
import edu.ucne.registrotecnicosap2.Data.Local.Entities.TecnicoEntity
import edu.ucne.registrotecnicosap2.Data.Local.Entities.TicketEntity

@Database(
    entities = [
        TecnicoEntity::class,
        PrioridadEntity::class,
        TicketEntity::class,
        MensajeEntity::class,
        SuplidorEntity::class
    ],
    version = 8,
    exportSchema = false
)

@TypeConverters(Converters::class)
abstract class TecnicoDb : RoomDatabase() {
    abstract fun tecnicoDao(): TecnicoDao
    abstract fun prioridadDao(): PrioridadDao
    abstract fun ticketDao(): TicketDao
    abstract fun mensajeDao(): MensajeDao
    abstract fun suplidorDao(): SuplidorDao
}
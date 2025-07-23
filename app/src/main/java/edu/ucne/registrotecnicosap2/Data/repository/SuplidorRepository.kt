package edu.ucne.registrotecnicosap2.Data.repository

import edu.ucne.registrotecnicosap2.Data.Local.Dao.SuplidorDao
import edu.ucne.registrotecnicosap2.Data.Local.Entities.SuplidorEntity
import edu.ucne.registrotecnicosap2.Data.Local.Entities.toEntity
import edu.ucne.registrotecnicosap2.Data.Remote.Dto.SuplidorDto
import edu.ucne.registrotecnicosap2.Data.Remote.RemoteDataSource
import edu.ucne.registrotecnicosap2.Data.Remote.Resource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject


class SuplidorRepository @Inject constructor(
    private val remoteDataSource: RemoteDataSource,
    private val suplidorDao: SuplidorDao
) {

    fun getSuplidores(): Flow<Resource<List<SuplidorDto>>> {
        return flow {
            var listasSuplidores: List<SuplidorDto> = emptyList()
            try {
                emit(Resource.Loading())
                val suplidores = remoteDataSource.getSuplidores()
                 val listaSuplidores = suplidores.map {
                    it.toEntity()
                }
                suplidorDao.save(listaSuplidores)
                listasSuplidores = suplidores

            } catch (e: Exception) {

                emit(Resource.Error("Error: ${e.localizedMessage ?: "Error desconocido"}"))
            }
            emit(Resource.Success(listasSuplidores))

        }
    }

    fun getSuplidor(id: Int): Flow<Resource<SuplidorDto>> {
        return flow {
            try {
                emit(Resource.Loading())
                val suplidor = remoteDataSource.getSuplidor(id)
                if (suplidor != null) {
                    emit(Resource.Success(suplidor))
                } else {
                    emit(Resource.Error("No se encontró el suplidor"))
                }
            } catch (e: Exception) {
                emit(Resource.Error("Error: ${e.localizedMessage ?: "Error desconocido"}"))
            }
        }
    }

    suspend fun saveSuplidor(suplidorDto: SuplidorDto) = remoteDataSource.saveSuplidor(suplidorDto)
    suspend fun editSuplidor(suplidorDto: SuplidorDto) = remoteDataSource.updateSuplidor(suplidorDto)
    suspend fun deleteSuplidor(id: Int) = remoteDataSource.deleteSuplidor(id)
}
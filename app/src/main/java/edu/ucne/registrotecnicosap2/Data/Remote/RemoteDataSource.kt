package edu.ucne.registrotecnicosap2.Data.Remote

import edu.ucne.registrotecnicosap2.Data.Remote.Dto.SuplidorDto
import javax.inject.Inject

class RemoteDataSource @Inject constructor(
    private val suplidorApi: SuplidorApi
) {
    suspend fun getSuplidores() = suplidorApi.getSuplidores()
    suspend fun getSuplidor(id: Int) = suplidorApi.getSuplidorById(id)
    suspend fun updateSuplidor(suplidorDto: SuplidorDto) = suplidorApi.updateSuplidor(suplidorDto.suplidorId, suplidorDto)
    suspend fun saveSuplidor(suplidorDto: SuplidorDto ) = suplidorApi.saveSuplidor(suplidorDto)
    suspend fun deleteSuplidor(id: Int) = suplidorApi.deleteSuplidor(id)
}
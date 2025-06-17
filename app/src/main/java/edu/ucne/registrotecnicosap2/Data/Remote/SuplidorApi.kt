package edu.ucne.registrotecnicosap2.Data.Remote

import edu.ucne.registrotecnicosap2.Data.Remote.Dto.SuplidorDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface SuplidorApi {
    @GET("api/SuplidoresEntities")
    suspend fun getSuplidores(): List<SuplidorDto>

    @GET("api/SuplidoresEntities/{id}")
    suspend fun getSuplidorById(@Path("id") id: Int): SuplidorDto

    @PUT("api/SuplidoresEntities/{id}")
    suspend fun updateSuplidor(@Path("id") id: Int?, @Body suplidorDto: SuplidorDto): SuplidorDto

    @POST("api/SuplidoresEntities")
    suspend fun saveSuplidor(@Body suplidorDto: SuplidorDto): SuplidorDto

    @DELETE("api/SuplidoresEntities/{id}")
    suspend fun deleteSuplidor(@Path("id") id: Int): Response<Unit>
}

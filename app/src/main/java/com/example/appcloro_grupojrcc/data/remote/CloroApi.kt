package com.example.appcloro_grupojrcc.data.remote

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query
import retrofit2.Response
import retrofit2.http.DELETE
import retrofit2.http.PUT
import retrofit2.http.Path

interface CloroApi {

    // Mediciones posteriores a la fecha indicada (0 = todas)
    @GET("api/mediciones")
    suspend fun mediciones(@Query("desde") desde: Long): List<MedicionRemota>

    @POST("api/mediciones")
    suspend fun subir(@Body nuevas: List<NuevaMedicionRemota>): List<MedicionRemota>

    @GET("api/puntos")
    suspend fun listarPuntos(): List<PuntoRemoto>

    @POST("api/puntos")
    suspend fun crearPunto(@Body punto: PuntoRemoto): PuntoRemoto

    @PUT("api/puntos/{id}")
    suspend fun actualizarPunto(@Path("id") id: Int, @Body punto: PuntoRemoto): PuntoRemoto

    @DELETE("api/puntos/{id}")
    suspend fun eliminarPunto(@Path("id") id: Int): Response<Unit>

}
package com.example.appcloro_grupojrcc.data.repository

import com.example.appcloro_grupojrcc.data.remote.ClienteClima
import com.example.appcloro_grupojrcc.data.remote.ClimaActual
import com.example.appcloro_grupojrcc.data.remote.ClimaApi

class ClimaRepository(private val api: ClimaApi = ClienteClima.api) {
    // Coordenadas de Santiago
    suspend fun climaActual(): ClimaActual = api.obtenerClima(-33.45, -70.66).current
}
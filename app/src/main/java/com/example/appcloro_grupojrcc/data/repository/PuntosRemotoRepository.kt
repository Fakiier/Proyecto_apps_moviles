package com.example.appcloro_grupojrcc.data.repository

import com.example.appcloro_grupojrcc.data.remote.ClienteApi
import com.example.appcloro_grupojrcc.data.remote.CloroApi
import com.example.appcloro_grupojrcc.data.remote.PuntoRemoto

class PuntosRemotoRepository(private val api: CloroApi = ClienteApi.api) {
    suspend fun listar() = api.listarPuntos()
    suspend fun crear(p: PuntoRemoto) = api.crearPunto(p)
    suspend fun actualizar(id: Int, p: PuntoRemoto) =
        api.actualizarPunto(id, p)
    suspend fun eliminar(id: Int) {
        val r = api.eliminarPunto(id)
        if (!r.isSuccessful) throw Exception("Error ${r.code()} al borrar")
    }
}
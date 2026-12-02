package com.example.appcloro_grupojrcc

import com.example.appcloro_grupojrcc.data.remote.*
import com.example.appcloro_grupojrcc.data.repository.ClimaRepository
import com.example.appcloro_grupojrcc.data.repository.PuntosRemotoRepository
import io.mockk.*
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Test
import retrofit2.Response

class RepositoriosTest {
    private val api = mockk<CloroApi>()
    private val repo = PuntosRemotoRepository(api)
    private val punto = PuntoRemoto(1, "GN-01", "Granja Norte", "Galpón 1", "Bebedero")

    @Test fun listarDevuelveLosPuntos() = runTest {
        coEvery { api.listarPuntos() } returns listOf(punto)
        assertEquals(1, repo.listar().size)
    }

    @Test fun crearLlamaALaApi() = runTest {
        coEvery { api.crearPunto(punto) } returns punto
        assertEquals("GN-01", repo.crear(punto).codigo)
    }

    @Test fun actualizarLlamaALaApi() = runTest {
        coEvery { api.actualizarPunto(1, punto) } returns punto
        repo.actualizar(1, punto)
        coVerify { api.actualizarPunto(1, punto) }
    }

    @Test fun eliminarOk() = runTest {
        coEvery { api.eliminarPunto(1) } returns Response.success(Unit)
        repo.eliminar(1)
        coVerify { api.eliminarPunto(1) }
    }

    @Test(expected = Exception::class) fun eliminarConErrorLanzaExcepcion() = runTest {
        coEvery { api.eliminarPunto(1) } returns Response.error(404, "".toResponseBody(null))
        repo.eliminar(1)
    }

    @Test fun climaDevuelveDatosActuales() = runTest {
        val climaApi = mockk<ClimaApi>()
        coEvery { climaApi.obtenerClima(any(), any(), any()) } returns RespuestaClima(ClimaActual(20.5, 40))
        assertEquals(20.5, ClimaRepository(climaApi).climaActual().temperatura, 0.0)
    }
}
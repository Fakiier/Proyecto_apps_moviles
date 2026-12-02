package com.example.appcloro_grupojrcc

import com.example.appcloro_grupojrcc.data.remote.ClimaActual
import com.example.appcloro_grupojrcc.data.remote.PuntoRemoto
import com.example.appcloro_grupojrcc.data.repository.ClimaRepository
import com.example.appcloro_grupojrcc.data.repository.PuntosRemotoRepository
import com.example.appcloro_grupojrcc.ui.viewmodel.ClimaViewModel
import com.example.appcloro_grupojrcc.ui.viewmodel.GestionPuntosViewModel
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ViewModelsTest {
    private val repo = mockk<PuntosRemotoRepository>(relaxed = true)
    private val punto = PuntoRemoto(1, "GN-01", "Granja Norte", "Galpón 1", "Bebedero")

    @Before fun setUp() { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    @After fun tearDown() { Dispatchers.resetMain() }

    @Test fun cargarLlenaLaLista() {
        coEvery { repo.listar() } returns listOf(punto)
        val vm = GestionPuntosViewModel(repo)
        vm.cargar()
        assertEquals(1, vm.puntos.value.size)
    }

    @Test fun cargarSinServidorMuestraError() {
        coEvery { repo.listar() } throws Exception()
        val vm = GestionPuntosViewModel(repo)
        vm.cargar()
        assertEquals("No se pudo conectar con el servidor", vm.mensaje.value)
    }

    @Test fun guardarConCamposVaciosNoLlamaAlRepo() {
        val vm = GestionPuntosViewModel(repo)
        vm.guardar(null, "", "", "", "")
        assertEquals("Completa todos los campos", vm.mensaje.value)
        coVerify(exactly = 0) { repo.crear(any()) }
    }

    @Test fun guardarSinIdCrea() {
        val vm = GestionPuntosViewModel(repo)
        vm.guardar(null, "GN-01", "Granja Norte", "Galpón 1", "Bebedero")
        coVerify { repo.crear(any()) }
        assertEquals("Guardado", vm.mensaje.value)
    }

    @Test fun guardarConIdActualiza() {
        val vm = GestionPuntosViewModel(repo)
        vm.guardar(1, "GN-01", "Granja Norte", "Galpón 1", "Bebedero")
        coVerify { repo.actualizar(1, any()) }
    }

    @Test fun guardarConErrorMuestraMensaje() {
        coEvery { repo.crear(any()) } throws Exception()
        val vm = GestionPuntosViewModel(repo)
        vm.guardar(null, "GN-01", "Granja Norte", "Galpón 1", "Bebedero")
        assertEquals("Error al guardar", vm.mensaje.value)
    }

    @Test fun eliminarOk() {
        val vm = GestionPuntosViewModel(repo)
        vm.eliminar(1)
        assertEquals("Eliminado", vm.mensaje.value)
    }

    @Test fun eliminarConError() {
        coEvery { repo.eliminar(1) } throws Exception()
        val vm = GestionPuntosViewModel(repo)
        vm.eliminar(1)
        assertEquals("Error al eliminar", vm.mensaje.value)
    }

    @Test fun mensajeLeidoLoBorra() {
        val vm = GestionPuntosViewModel(repo)
        vm.guardar(null, "", "", "", "")
        vm.mensajeLeido()
        assertNull(vm.mensaje.value)
    }

    @Test fun climaOk() {
        val climaRepo = mockk<ClimaRepository>()
        coEvery { climaRepo.climaActual() } returns ClimaActual(20.5, 40)
        val vm = ClimaViewModel(climaRepo)
        vm.cargar()
        assertEquals("Clima: 20.5 °C · Humedad 40%", vm.texto.value)
    }

    @Test fun climaSinInternet() {
        val climaRepo = mockk<ClimaRepository>()
        coEvery { climaRepo.climaActual() } throws Exception()
        val vm = ClimaViewModel(climaRepo)
        vm.cargar()
        assertEquals("Clima no disponible", vm.texto.value)
    }
}
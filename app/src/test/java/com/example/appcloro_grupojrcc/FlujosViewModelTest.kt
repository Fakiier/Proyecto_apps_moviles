package com.example.appcloro_grupojrcc

import com.example.appcloro_grupojrcc.data.model.*
import com.example.appcloro_grupojrcc.data.repository.*
import com.example.appcloro_grupojrcc.data.sync.*
import com.example.appcloro_grupojrcc.ui.viewmodel.*
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

// Pruebas de los ViewModels que leen Flows de los repositorios (alertas, mediciones y panel).
// Los repositorios son mocks que devuelven listas fijas con flowOf(...).
@OptIn(ExperimentalCoroutinesApi::class)
class FlujosViewModelTest {
    private val alertasRepo = mockk<AlertasRepository>(relaxed = true)
    private val medicionesRepo = mockk<MedicionesRepository>(relaxed = true)

    @Before fun setUp() { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    @After fun tearDown() { Dispatchers.resetMain() }

    // Datos de prueba
    private fun alerta(id: Int, abierta: Boolean = true) =
        Alerta(id, id, 100 + id, EstadoCloro.CRITICO, TipoDesviacion.INSUFICIENTE, "01-12-2026 10:00", abierta)
    private fun accion(alertaId: Int) =
        AccionCorrectiva(alertaId, alertaId, alertaId, 1, "Se ajustó el dosificador", "Ana", "01-12-2026 11:00")
    private fun medicion(puntoId: Int, nivel: Double) =
        Medicion(puntoId, puntoId, nivel, "01-12-2026 12:00", "Ana")

    // Los StateFlow con WhileSubscribed solo calculan si alguien los está "escuchando".
    // Por eso en cada prueba lanzamos un collect en segundo plano.

    // ---------- AlertasViewModel ----------

    private fun crearAlertasVm(): AlertasViewModel {
        every { alertasRepo.alertas() } returns flowOf(listOf(
            alerta(1, abierta = false),   // cerrada
            alerta(2),                    // abierta, sin acciones
            alerta(3),                    // con acción, pero medición fuera de rango
            alerta(4)                     // con acción y medición normal -> se puede cerrar
        ))
        every { alertasRepo.acciones() } returns flowOf(listOf(accion(3), accion(4)))
        every { medicionesRepo.ultimas() } returns flowOf(listOf(medicion(3, 1.0), medicion(4, 4.0)))
        return AlertasViewModel(alertasRepo, medicionesRepo)
    }

    @Test fun alAbrirRevisaSiHayQueGenerarAlertas() {
        crearAlertasVm()
        coVerify(exactly = 2) { alertasRepo.generarSiCorresponde(any()) }  // una por cada medición
    }

    @Test fun listaIndicaPorQueNoSePuedeCerrar() = runTest {
        val vm = crearAlertasVm()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.lista.collect() }
        val bloqueos = vm.lista.value.map { it.bloqueo }
        assertEquals(listOf(
            null,
            "Falta registrar una acción correctiva",
            "Falta una medición dentro del rango normal",
            null
        ), bloqueos)
    }

    @Test fun cerrarSoloSiNoHayBloqueo() = runTest {
        val vm = crearAlertasVm()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.lista.collect() }
        vm.cerrar(4, "Pedro")     // sin bloqueo -> se cierra
        vm.cerrar(2, "Pedro")     // bloqueada -> no se cierra
        vm.cerrar(99, "Pedro")    // no existe -> no pasa nada
        coVerify(exactly = 1) { alertasRepo.cerrar(any(), any()) }
        coVerify { alertasRepo.cerrar(4, "Pedro") }
    }

    @Test fun registrarYEliminarAccionLlamanAlRepo() {
        val vm = crearAlertasVm()
        vm.registrarAccion(accion(2))
        vm.eliminarAccion(2)
        coVerify { alertasRepo.registrarAccion(accion(2)) }
        coVerify { alertasRepo.eliminarAccion(2) }
    }

    // ---------- MedicionesViewModel ----------

    private val sincronizador = mockk<SincronizadorMediciones>()
    private val prefs = mockk<PreferenciasSync>()

    private fun crearMedicionesVm(resultado: ResultadoSync): MedicionesViewModel {
        every { medicionesRepo.cantidadPendientes() } returns flowOf(2)
        every { prefs.momentoUltimaSync } returns flowOf(0L)
        coEvery { sincronizador.sincronizar() } returns resultado
        return MedicionesViewModel(medicionesRepo, sincronizador, prefs)
    }

    @Test fun alAbrirInicializaYSincroniza() {
        crearMedicionesVm(ResultadoSync.Exito(0, 0))
        coVerify { medicionesRepo.inicializar() }
        coVerify { sincronizador.sincronizar() }
    }

    @Test fun muestraCantidadDePendientes() = runTest {
        val vm = crearMedicionesVm(ResultadoSync.Exito(0, 0))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.pendientes.collect() }
        assertEquals(2, vm.pendientes.value)
    }

    @Test fun sincronizarConExito() {
        val vm = crearMedicionesVm(ResultadoSync.Exito(1, 3))
        vm.sincronizar()
        assertEquals("Sincronizado: 1 enviadas, 3 nuevas", vm.mensajeSync.value)
        assertFalse(vm.sincronizando.value)
    }

    @Test fun sincronizarSinConexion() {
        val vm = crearMedicionesVm(ResultadoSync.SinConexion)
        vm.sincronizar()
        assertEquals("Sin conexión con el servidor", vm.mensajeSync.value)
    }

    @Test fun sincronizarConErrorYLuegoLeerMensaje() {
        val vm = crearMedicionesVm(ResultadoSync.Error("El servidor respondió 500"))
        vm.sincronizar()
        assertEquals("El servidor respondió 500", vm.mensajeSync.value)
        vm.mensajeLeido()
        assertNull(vm.mensajeSync.value)
    }

    @Test fun registrarEHistorialUsanElRepo() {
        val vm = crearMedicionesVm(ResultadoSync.Exito(0, 0))
        val m = medicion(1, 3.5)
        vm.registrar(m)
        vm.historial(1, RangoHistorial.DIA)
        coVerify { medicionesRepo.registrar(m) }
        verify { medicionesRepo.historial(1, any<Long>()) }
    }

    // ---------- PanelJefaturaViewModel ----------

    @Test fun panelResumeGranjasAlertasYPendientes() = runTest {
        every { medicionesRepo.ultimas() } returns flowOf(emptyList())
        every { medicionesRepo.cantidadPendientes() } returns flowOf(3)
        every { alertasRepo.alertas() } returns flowOf(listOf(alerta(1, abierta = false), alerta(2)))
        val vm = PanelJefaturaViewModel(CloroRepository().obtenerPuntos(), medicionesRepo, alertasRepo)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.ui.collect() }

        assertEquals(3, vm.ui.value.granjas.size)       // Norte, Sur y Centro
        assertEquals(1, vm.ui.value.alertasAbiertas)    // solo la alerta 2 está abierta
        assertEquals(3, vm.ui.value.pendientesSync)
    }
}

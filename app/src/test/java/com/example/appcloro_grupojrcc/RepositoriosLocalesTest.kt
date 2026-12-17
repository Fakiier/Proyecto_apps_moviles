package com.example.appcloro_grupojrcc

import com.example.appcloro_grupojrcc.data.local.*
import com.example.appcloro_grupojrcc.data.model.*
import com.example.appcloro_grupojrcc.data.repository.*
import io.mockk.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

// Pruebas de los repositorios que usan Room. Los DAO se reemplazan por mocks (MockK),
// así no se necesita una base de datos real.
class RepositoriosLocalesTest {

    // ---------- CloroRepository (datos fijos) ----------

    @Test fun cloroRepoTiene12Puntos() {
        assertEquals(12, CloroRepository().obtenerPuntos().size)
    }

    @Test fun validarUsuarioCorrectoEIncorrecto() {
        val repo = CloroRepository()
        assertEquals(Rol.JEFATURA, repo.validarUsuario("jefatura@cloro.cl", "1234")?.rol)
        assertNull(repo.validarUsuario("jefatura@cloro.cl", "mala"))
    }

    // ---------- AlertasRepositoryRoom ----------

    private val alertaDao = mockk<AlertaDao>(relaxed = true)
    private val accionDao = mockk<AccionDao>(relaxed = true)
    private val alertasRepo = AlertasRepositoryRoom(alertaDao, accionDao)

    @Test fun alertasConvierteEntidadesAModelo() = runTest {
        val entidad = AlertaEntity(1, 2, 10, EstadoCloro.CRITICO, TipoDesviacion.INSUFICIENTE, 0L)
        every { alertaDao.todas() } returns flowOf(listOf(entidad))
        val alertas = alertasRepo.alertas().first()
        assertEquals(2, alertas[0].puntoId)
    }

    @Test fun accionesConvierteEntidadesAModelo() = runTest {
        val entidad = AccionEntity(1, 1, 2, 10, "Se ajustó el dosificador", "Ana", "01-12-2026 10:00")
        every { accionDao.todas() } returns flowOf(listOf(entidad))
        assertEquals("Ana", alertasRepo.acciones().first()[0].responsable)
    }

    @Test fun medicionNormalNoGeneraAlerta() = runTest {
        val normal = Medicion(1, 1, 4.0, "01-12-2026 10:00", "Ana")
        assertFalse(alertasRepo.generarSiCorresponde(normal))
        coVerify(exactly = 0) { alertaDao.insertar(any()) }   // no se guardó nada
    }

    @Test fun nivelBajoGeneraAlertaInsuficiente() = runTest {
        coEvery { alertaDao.insertar(any()) } returns 1L
        val baja = Medicion(1, 1, 1.0, "01-12-2026 10:00", "Ana")
        assertTrue(alertasRepo.generarSiCorresponde(baja))
        coVerify { alertaDao.insertar(match { it.tipo == TipoDesviacion.INSUFICIENTE }) }
    }

    @Test fun nivelAltoGeneraAlertaExcesivo() = runTest {
        coEvery { alertaDao.insertar(any()) } returns 2L
        val alta = Medicion(2, 1, 7.0, "01-12-2026 10:00", "Ana")
        assertTrue(alertasRepo.generarSiCorresponde(alta))
        coVerify { alertaDao.insertar(match { it.tipo == TipoDesviacion.EXCESIVO }) }
    }

    @Test fun registrarAccionLaGuarda() = runTest {
        val accion = AccionCorrectiva(0, 1, 2, 10, "Se ajustó el dosificador", "Ana", "01-12-2026 10:00")
        alertasRepo.registrarAccion(accion)
        coVerify { accionDao.insertar(any()) }
    }

    @Test fun eliminarAccionLaBorraDelDao() = runTest {
        alertasRepo.eliminarAccion(7)
        coVerify { accionDao.eliminar(7) }
    }

    @Test fun cerrarCierraAlertaYResuelveAcciones() = runTest {
        alertasRepo.cerrar(5, "Pedro")
        coVerify { alertaDao.cerrar(5, any(), "Pedro") }
        coVerify { accionDao.marcarDeAlerta(5, EstadoResolucion.RESUELTA) }
    }

    // ---------- MedicionesRepositoryRoom ----------

    private val medicionDao = mockk<MedicionDao>(relaxed = true)
    private val medicionesRepo = MedicionesRepositoryRoom(medicionDao, CloroRepository().obtenerPuntos())
    private val entidad = MedicionEntity(1, 3, 4.5, 0L, "Ana")

    @Test fun historialSinFechaPideDesdeCero() = runTest {
        every { medicionDao.historial(3, 0L) } returns flowOf(listOf(entidad))
        assertEquals(4.5, medicionesRepo.historial(3).first()[0].nivelCloro, 0.0)
    }

    @Test fun ultimasYPendientes() = runTest {
        every { medicionDao.ultimasPorPunto() } returns flowOf(listOf(entidad))
        every { medicionDao.cantidadPendientes() } returns flowOf(2)
        assertEquals(1, medicionesRepo.ultimas().first().size)
        assertEquals(2, medicionesRepo.cantidadPendientes().first())
    }

    @Test fun registrarInsertaEnElDao() = runTest {
        medicionesRepo.registrar(Medicion(0, 3, 4.5, "01-12-2026 10:00", "Ana"))
        coVerify { medicionDao.insertar(any()) }
    }

    @Test fun inicializarConTablaVaciaSiembraDatos() = runTest {
        coEvery { medicionDao.contar() } returns 0
        medicionesRepo.inicializar()
        coVerify { medicionDao.insertarTodas(any()) }
    }

    @Test fun inicializarConDatosNoSiembra() = runTest {
        coEvery { medicionDao.contar() } returns 50
        medicionesRepo.inicializar()
        coVerify(exactly = 0) { medicionDao.insertarTodas(any()) }
    }
}

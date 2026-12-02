package com.example.appcloro_grupojrcc

import com.example.appcloro_grupojrcc.data.model.*
import com.example.appcloro_grupojrcc.ui.viewmodel.*
import org.junit.Assert.*
import org.junit.Test

// Pruebas de los ViewModels que solo validan formularios (no usan corrutinas ni repositorios remotos).
class FormulariosViewModelTest {

    // ---------- LoginViewModel ----------

    @Test fun loginCorreoInvalidoMuestraError() {
        val vm = LoginViewModel()
        vm.onCorreoChange("hola")
        assertNotNull(vm.ui.value.errorCorreo)
        vm.onCorreoChange("")            // vacío: no se muestra error mientras escribe
        assertNull(vm.ui.value.errorCorreo)
    }

    @Test fun loginClaveCortaMuestraError() {
        val vm = LoginViewModel()
        vm.onClaveChange("12")
        assertNotNull(vm.ui.value.errorClave)
        vm.onClaveChange("")
        assertNull(vm.ui.value.errorClave)
    }

    @Test fun alternarVerClave() {
        val vm = LoginViewModel()
        vm.alternarVerClave()
        assertTrue(vm.ui.value.verClave)
    }

    @Test fun ingresarConCamposVaciosNoEntra() {
        val vm = LoginViewModel()
        assertFalse(vm.ingresar { _, _ -> true })
        assertNotNull(vm.ui.value.errorCorreo)
        assertNotNull(vm.ui.value.errorClave)
    }

    @Test fun ingresarConClaveIncorrecta() {
        val vm = LoginViewModel()
        vm.onCorreoChange("jefatura@cloro.cl")
        vm.onClaveChange("9999")
        assertFalse(vm.ingresar { _, _ -> false })   // simulamos que las credenciales no existen
        assertEquals("Correo o contraseña incorrectos", vm.ui.value.errorGeneral)
    }

    @Test fun ingresarConDatosCorrectos() {
        val vm = LoginViewModel()
        vm.onCorreoChange("jefatura@cloro.cl")
        vm.onClaveChange("1234")
        assertTrue(vm.ingresar { _, _ -> true })
    }

    // ---------- CloroViewModel ----------

    @Test fun iniciarSesionGuardaUsuarioYRol() {
        val vm = CloroViewModel()
        assertTrue(vm.iniciarSesion("jefatura@cloro.cl", "1234"))
        assertEquals(Rol.JEFATURA, vm.rol.value)
        assertFalse(vm.iniciarSesion("jefatura@cloro.cl", "mala"))
    }

    @Test fun cerrarSesionLimpiaUsuario() {
        val vm = CloroViewModel()
        vm.iniciarSesion("operario1@cloro.cl", "1234")
        vm.cerrarSesion()
        assertNull(vm.usuario.value)
        assertNull(vm.rol.value)
    }

    @Test fun puntoPorIdBuscaElPunto() {
        assertEquals("GN-01", CloroViewModel().puntoPorId(1)?.codigo)
    }

    // ---------- RegistroMedicionViewModel ----------

    @Test fun nivelValidoCalculaEstado() {
        val vm = RegistroMedicionViewModel()
        vm.onNivelChange("3,5")
        assertEquals(EstadoCloro.NORMAL, vm.ui.value.estadoPrevio)
    }

    @Test fun nivelInvalidoMuestraError() {
        val vm = RegistroMedicionViewModel()
        vm.onNivelChange("abc")
        assertNotNull(vm.ui.value.errores.nivel)
        assertNull(vm.ui.value.estadoPrevio)
        vm.onNivelChange("")
        assertNull(vm.ui.value.errores.nivel)
    }

    @Test fun fechaInvalidaMuestraError() {
        val vm = RegistroMedicionViewModel()
        vm.onFechaChange("ayer")
        assertNotNull(vm.ui.value.errores.fecha)
        vm.onFechaChange("")
        assertNull(vm.ui.value.errores.fecha)
    }

    @Test fun registroConErroresDevuelveNull() {
        val vm = RegistroMedicionViewModel()
        assertNull(vm.validarYCrear(1, "Ana"))     // nivel vacío
        assertTrue(vm.ui.value.errores.hayErrores)
    }

    @Test fun registroValidoCreaMedicion() {
        val vm = RegistroMedicionViewModel()
        vm.onNivelChange("3,5")                   // la fecha por defecto es "ahora"
        val medicion = vm.validarYCrear(1, "Ana")
        assertEquals(3.5, medicion!!.nivelCloro, 0.0)
        assertTrue(vm.ui.value.guardada)
    }

    // ---------- AccionViewModel ----------

    private val alerta = Alerta(7, 2, 10, EstadoCloro.CRITICO, TipoDesviacion.INSUFICIENTE, "01-12-2026 10:00")

    @Test fun accionConDescripcionCortaNoSeCrea() {
        val vm = AccionViewModel()
        vm.onDescripcionChange("corto")
        assertNull(vm.validarYCrear(alerta, "Ana"))
        assertNotNull(vm.ui.value.error)
    }

    @Test fun accionValidaSeCreaConFoto() {
        val vm = AccionViewModel()
        vm.onDescripcionChange("Se ajustó el dosificador de cloro")
        vm.onFotoChange("foto.jpg")
        val accion = vm.validarYCrear(alerta, "Ana")
        assertEquals(7, accion!!.alertaId)
        assertEquals("foto.jpg", accion.fotoUri)
        assertTrue(vm.ui.value.guardada)
    }
}

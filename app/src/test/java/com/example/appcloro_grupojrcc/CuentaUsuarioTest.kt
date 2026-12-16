package com.example.appcloro_grupojrcc

import com.example.appcloro_grupojrcc.data.model.*
import com.example.appcloro_grupojrcc.data.repository.CloroRepository
import com.example.appcloro_grupojrcc.ui.viewmodel.*
import org.junit.Assert.*
import org.junit.Test

// Pruebas del rol ADMINISTRADOR y de registro, recuperar contraseña y editar perfil.
class CuentaUsuarioTest {

    @Test fun administradorIniciaSesion() {
        val vm = CloroViewModel()
        assertTrue(vm.iniciarSesion("admin@cloro.cl", "1234"))
        assertEquals(Rol.ADMINISTRADOR, vm.rol.value)
    }

    // ---------- Herencia de Usuario ----------

    @Test fun cadaCuentaUsaLaSubclaseDeSuRol() {
        val repo = CloroRepository()
        assertTrue(repo.validarUsuario("operario1@cloro.cl", "1234") is Operario)
        assertTrue(repo.validarUsuario("supervisor1@cloro.cl", "1234") is Supervisor)
        assertTrue(repo.validarUsuario("jefatura@cloro.cl", "1234") is Jefatura)
        assertTrue(repo.validarUsuario("admin@cloro.cl", "1234") is Administrador)
    }

    @Test fun cadaRolDescribeSusPropiosPermisos() {
        val usuarios: List<Usuario> = listOf(
            Operario("a@b.cl", "1234", "Ana", listOf()),
            Supervisor("a@b.cl", "1234", "Ana", listOf()),
            Jefatura("a@b.cl", "1234", "Ana", listOf()),
            Administrador("a@b.cl", "1234", "Ana", listOf())
        )
        assertEquals(4, usuarios.map { it.descripcionPermisos() }.toSet().size)
    }

    // ---------- Registro ----------

    private fun formularioRegistro(correo: String) = RegistroUsuarioViewModel().apply {
        onNombreChange("Nuevo Usuario")
        onCorreoChange(correo)
        onClaveChange("clave1")
        onConfirmarChange("clave1")
        onGranjaChange("Granja Sur")
    }

    @Test fun registroVacioMuestraTodosLosErrores() {
        val vm = RegistroUsuarioViewModel()
        assertFalse(vm.registrar { _, _, _, _ -> true })
        val ui = vm.ui.value
        assertNotNull(ui.errorNombre)
        assertNotNull(ui.errorCorreo)
        assertNotNull(ui.errorClave)
        assertNotNull(ui.errorConfirmar)
        assertNotNull(ui.errorGranja)
    }

    @Test fun usuarioRegistradoIngresaComoOperario() {
        val cloro = CloroViewModel()
        assertTrue(formularioRegistro("nuevo@cloro.cl").registrar(cloro::registrar))
        assertTrue(cloro.iniciarSesion("nuevo@cloro.cl", "clave1"))
        assertEquals(Rol.OPERARIO, cloro.rol.value)
        assertEquals(listOf("Granja Sur"), cloro.usuario.value?.granjas)
    }

    @Test fun correoRepetidoNoSeRegistra() {
        val vm = formularioRegistro("admin@cloro.cl")
        assertFalse(vm.registrar(CloroViewModel()::registrar))
        assertNotNull(vm.ui.value.errorGeneral)
    }

    // ---------- Recuperar contraseña ----------

    @Test fun recuperarCambiaLaClave() {
        val cloro = CloroViewModel()
        val vm = RecuperarClaveViewModel()
        vm.onCorreoChange("operario1@cloro.cl")
        vm.onClaveChange("nueva1")
        vm.onConfirmarChange("otra")
        assertFalse(vm.recuperar(cloro::recuperarClave))     // no coinciden
        assertNotNull(vm.ui.value.errorConfirmar)
        vm.onConfirmarChange("nueva1")
        assertTrue(vm.recuperar(cloro::recuperarClave))
        assertFalse(cloro.iniciarSesion("operario1@cloro.cl", "1234"))
        assertTrue(cloro.iniciarSesion("operario1@cloro.cl", "nueva1"))
    }

    @Test fun recuperarCorreoDesconocidoMuestraError() {
        val vm = RecuperarClaveViewModel()
        vm.onCorreoChange("nadie@cloro.cl")
        vm.onClaveChange("nueva1")
        vm.onConfirmarChange("nueva1")
        assertFalse(vm.recuperar(CloroViewModel()::recuperarClave))
        assertNotNull(vm.ui.value.errorGeneral)
    }

    // ---------- Perfil ----------

    @Test fun perfilCambiaNombreYMantieneClaveVacia() {
        val cloro = CloroViewModel().apply { iniciarSesion("operario1@cloro.cl", "1234") }
        val vm = PerfilViewModel()
        vm.cargar("Carlos Rojas")
        vm.onNombreChange("Carlos R.")
        assertTrue(vm.guardar(cloro::actualizarPerfil))
        assertEquals("Carlos R.", cloro.usuario.value?.nombre)
        assertTrue(cloro.iniciarSesion("operario1@cloro.cl", "1234"))
    }

    @Test fun perfilValidaNombreYClave() {
        val vm = PerfilViewModel()
        vm.cargar("Al")
        vm.onClaveChange("12")
        assertFalse(vm.guardar { _, _ -> true })
        assertNotNull(vm.ui.value.errorNombre)
        assertNotNull(vm.ui.value.errorClave)
        assertNotNull(vm.ui.value.errorConfirmar)
    }

    @Test fun sinSesionNoSeActualizaElPerfil() {
        assertFalse(CloroViewModel().actualizarPerfil("Ana", ""))
    }
}

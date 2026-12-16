package com.example.appcloro_grupojrcc.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.example.appcloro_grupojrcc.data.model.Operario
import com.example.appcloro_grupojrcc.data.model.Rol
import com.example.appcloro_grupojrcc.data.model.Usuario
import com.example.appcloro_grupojrcc.data.repository.CloroRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class CloroViewModel : ViewModel(){
    private val repo = CloroRepository()
    private val _puntos = MutableStateFlow(repo.obtenerPuntos())
    val puntos = _puntos.asStateFlow()

    private val _usuario = MutableStateFlow<Usuario?>(null)
    val usuario = _usuario.asStateFlow()
    private val _rol = MutableStateFlow<Rol?>(null)
    val rol = _rol.asStateFlow()

    fun iniciarSesion(correo: String, clave: String): Boolean {
        val u = repo.validarUsuario(correo, clave) ?: return false
        _usuario.value = u
        _rol.value = u.rol
        return true
    }

    fun cerrarSesion() {
        _usuario.value = null
        _rol.value = null }

    // Los usuarios nuevos se registran como operarios de la granja elegida
    fun registrar(nombre: String, correo: String, clave: String, granja: String): Boolean =
        repo.registrarUsuario(Operario(correo.trim(), clave, nombre.trim(), listOf(granja)))

    fun recuperarClave(correo: String, nueva: String): Boolean = repo.cambiarClave(correo, nueva)

    // Edita el perfil del usuario conectado. Si la clave viene vacía, se mantiene la anterior.
    fun actualizarPerfil(nombre: String, nuevaClave: String): Boolean {
        val u = _usuario.value ?: return false
        u.nombre = nombre.trim()
        if (nuevaClave.isNotEmpty()) u.clave = nuevaClave
        return true
    }

    fun puntoPorId(id: Int ) = _puntos.value.find{ it.id == id }
}
package com.example.appcloro_grupojrcc.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.example.appcloro_grupojrcc.validacion.ValidadorLogin
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class RegistroUsuarioUiState(
    val nombre: String = "",
    val correo: String = "",
    val clave: String = "",
    val confirmar: String = "",
    val granja: String = "",
    val errorNombre: String? = null,
    val errorCorreo: String? = null,
    val errorClave: String? = null,
    val errorConfirmar: String? = null,
    val errorGranja: String? = null,
    val errorGeneral: String? = null
)

class RegistroUsuarioViewModel : ViewModel() {

    private val _ui = MutableStateFlow(RegistroUsuarioUiState())
    val ui = _ui.asStateFlow()

    // Al escribir se borra el error de ese campo
    fun onNombreChange(t: String) = _ui.update { it.copy(nombre = t, errorNombre = null, errorGeneral = null) }
    fun onCorreoChange(t: String) = _ui.update { it.copy(correo = t, errorCorreo = null, errorGeneral = null) }
    fun onClaveChange(t: String) = _ui.update { it.copy(clave = t, errorClave = null) }
    fun onConfirmarChange(t: String) = _ui.update { it.copy(confirmar = t, errorConfirmar = null) }
    fun onGranjaChange(t: String) = _ui.update { it.copy(granja = t, errorGranja = null) }

    // Valida todo el formulario y, si está bien, llama a guardar. Devuelve true si se registró.
    fun registrar(guardar: (String, String, String, String) -> Boolean): Boolean {
        val a = _ui.value
        val errorNombre = ValidadorLogin.validarNombre(a.nombre)
        val errorCorreo = ValidadorLogin.validarCorreo(a.correo)
        val errorClave = ValidadorLogin.validarClave(a.clave)
        val errorConfirmar = ValidadorLogin.validarConfirmacion(a.clave, a.confirmar)
        val errorGranja = if (a.granja.isBlank()) "Selecciona una granja" else null

        if (listOf(errorNombre, errorCorreo, errorClave, errorConfirmar, errorGranja).any { it != null }) {
            _ui.update {
                it.copy(
                    errorNombre = errorNombre, errorCorreo = errorCorreo, errorClave = errorClave,
                    errorConfirmar = errorConfirmar, errorGranja = errorGranja
                )
            }
            return false
        }
        val ok = guardar(a.nombre, a.correo, a.clave, a.granja)
        if (!ok) _ui.update { it.copy(errorGeneral = "Ese correo ya está registrado") }
        return ok
    }
}

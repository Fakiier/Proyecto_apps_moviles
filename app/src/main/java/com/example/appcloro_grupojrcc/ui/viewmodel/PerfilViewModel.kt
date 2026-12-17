package com.example.appcloro_grupojrcc.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.example.appcloro_grupojrcc.validacion.ValidadorLogin
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class PerfilUiState(
    val nombre: String = "",
    val clave: String = "",
    val confirmar: String = "",
    val errorNombre: String? = null,
    val errorClave: String? = null,
    val errorConfirmar: String? = null
)

class PerfilViewModel : ViewModel() {

    private val _ui = MutableStateFlow(PerfilUiState())
    val ui = _ui.asStateFlow()

    // Carga el nombre actual del usuario en el formulario
    fun cargar(nombre: String) = _ui.update { PerfilUiState(nombre = nombre) }

    fun onNombreChange(t: String) = _ui.update { it.copy(nombre = t, errorNombre = null) }
    fun onClaveChange(t: String) = _ui.update { it.copy(clave = t, errorClave = null) }
    fun onConfirmarChange(t: String) = _ui.update { it.copy(confirmar = t, errorConfirmar = null) }

    // La contraseña es opcional: si se deja vacía no se valida ni se cambia.
    fun guardar(actualizar: (String, String) -> Boolean): Boolean {
        val a = _ui.value
        val errorNombre = ValidadorLogin.validarNombre(a.nombre)
        var errorClave: String? = null
        var errorConfirmar: String? = null
        if (a.clave.isNotEmpty()) {
            errorClave = ValidadorLogin.validarClave(a.clave)
            errorConfirmar = ValidadorLogin.validarConfirmacion(a.clave, a.confirmar)
        }
        if (errorNombre != null || errorClave != null || errorConfirmar != null) {
            _ui.update { it.copy(errorNombre = errorNombre, errorClave = errorClave, errorConfirmar = errorConfirmar) }
            return false
        }
        return actualizar(a.nombre, a.clave)
    }
}

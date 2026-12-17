package com.example.appcloro_grupojrcc.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.example.appcloro_grupojrcc.validacion.ValidadorLogin
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class RecuperarClaveUiState(
    val correo: String = "",
    val clave: String = "",
    val confirmar: String = "",
    val errorCorreo: String? = null,
    val errorClave: String? = null,
    val errorConfirmar: String? = null,
    val errorGeneral: String? = null
)

class RecuperarClaveViewModel : ViewModel() {

    private val _ui = MutableStateFlow(RecuperarClaveUiState())
    val ui = _ui.asStateFlow()

    fun onCorreoChange(t: String) = _ui.update { it.copy(correo = t, errorCorreo = null, errorGeneral = null) }
    fun onClaveChange(t: String) = _ui.update { it.copy(clave = t, errorClave = null) }
    fun onConfirmarChange(t: String) = _ui.update { it.copy(confirmar = t, errorConfirmar = null) }

    // Valida y, si está bien, llama a cambiar. Devuelve true si se cambió la contraseña.
    fun recuperar(cambiar: (String, String) -> Boolean): Boolean {
        val a = _ui.value
        val errorCorreo = ValidadorLogin.validarCorreo(a.correo)
        val errorClave = ValidadorLogin.validarClave(a.clave)
        val errorConfirmar = ValidadorLogin.validarConfirmacion(a.clave, a.confirmar)

        if (errorCorreo != null || errorClave != null || errorConfirmar != null) {
            _ui.update { it.copy(errorCorreo = errorCorreo, errorClave = errorClave, errorConfirmar = errorConfirmar) }
            return false
        }
        val ok = cambiar(a.correo.trim(), a.clave)
        if (!ok) _ui.update { it.copy(errorGeneral = "No existe una cuenta con ese correo") }
        return ok
    }
}

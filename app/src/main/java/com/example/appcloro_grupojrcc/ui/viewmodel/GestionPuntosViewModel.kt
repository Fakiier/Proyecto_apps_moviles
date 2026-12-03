package com.example.appcloro_grupojrcc.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appcloro_grupojrcc.data.remote.PuntoRemoto
import com.example.appcloro_grupojrcc.data.repository.PuntosRemotoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class GestionPuntosViewModel(
    private val repo: PuntosRemotoRepository = PuntosRemotoRepository()
) : ViewModel() {
    private val _puntos = MutableStateFlow<List<PuntoRemoto>>(emptyList())
    val puntos = _puntos.asStateFlow()
    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje = _mensaje.asStateFlow()

    fun cargar() = viewModelScope.launch {
        try { _puntos.value = repo.listar() }
        catch (e: Exception) { e.printStackTrace(); _mensaje.value = "No se pudo conectar con el servidor" }
    }

    fun guardar(id: Int?, codigo: String, granja: String, nombre: String, tipo: String) {
        if (codigo.isBlank() || granja.isBlank() || nombre.isBlank() || tipo.isBlank()) {
            _mensaje.value = "Completa todos los campos"; return
        }
        val p = PuntoRemoto(id, codigo, granja, nombre, tipo)
        viewModelScope.launch {
            try {
                if (id == null) repo.crear(p) else repo.actualizar(id, p)
                _mensaje.value = "Guardado"
                cargar()
            } catch (e: Exception) { e.printStackTrace(); _mensaje.value = "Error al guardar" }
        }
    }

    fun eliminar(id: Int) = viewModelScope.launch {
        try { repo.eliminar(id); _mensaje.value = "Eliminado"; cargar() }
        catch (e: Exception) { _mensaje.value = "Error al eliminar" }
    }

    fun mensajeLeido() { _mensaje.value = null }
}
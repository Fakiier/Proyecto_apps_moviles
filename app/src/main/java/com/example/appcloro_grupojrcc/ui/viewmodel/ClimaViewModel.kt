package com.example.appcloro_grupojrcc.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appcloro_grupojrcc.data.repository.ClimaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ClimaViewModel(
    private val repo: ClimaRepository = ClimaRepository()
) : ViewModel() {
    private val _texto = MutableStateFlow("Cargando clima…")
    val texto = _texto.asStateFlow()

    fun cargar() = viewModelScope.launch {
        try {
            val c = repo.climaActual()
            _texto.value = "Clima: ${c.temperatura} °C · Humedad ${c.humedad}%"
        } catch (e: Exception) {
            _texto.value = "Clima no disponible"
        }
    }
}
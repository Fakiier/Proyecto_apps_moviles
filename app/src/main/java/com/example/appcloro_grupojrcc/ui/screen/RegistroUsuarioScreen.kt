package com.example.appcloro_grupojrcc.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.appcloro_grupojrcc.ui.viewmodel.RegistroUsuarioViewModel

private val granjas = listOf("Granja Norte", "Granja Sur", "Granja Centro")

@Composable
fun RegistroUsuarioScreen(
    vm: RegistroUsuarioViewModel = viewModel(),
    onRegistrar: (String, String, String, String) -> Boolean,
    onVolver: () -> Unit
) {
    val ui by vm.ui.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Crear cuenta", style = MaterialTheme.typography.headlineMedium)
        Text("Las cuentas nuevas quedan con rol Operario")

        CampoFormulario(ui.nombre, vm::onNombreChange, "Nombre", ui.errorNombre)
        CampoFormulario(ui.correo, vm::onCorreoChange, "Correo", ui.errorCorreo, tipo = KeyboardType.Email)
        CampoFormulario(ui.clave, vm::onClaveChange, "Contraseña", ui.errorClave, esClave = true)
        CampoFormulario(ui.confirmar, vm::onConfirmarChange, "Repetir contraseña", ui.errorConfirmar, esClave = true)

        Text("Granja")
        granjas.forEach { g ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = ui.granja == g, onClick = { vm.onGranjaChange(g) })
                Text(g)
            }
        }
        ui.errorGranja?.let { MensajeError(it) }
        ui.errorGeneral?.let { MensajeError(it) }

        Button(
            onClick = { if (vm.registrar(onRegistrar)) onVolver() },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Registrarme") }
        TextButton(onClick = onVolver) { Text("Volver al login") }
    }
}

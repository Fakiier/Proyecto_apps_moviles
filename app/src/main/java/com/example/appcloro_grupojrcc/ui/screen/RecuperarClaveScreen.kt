package com.example.appcloro_grupojrcc.ui.screen

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.appcloro_grupojrcc.ui.viewmodel.RecuperarClaveViewModel

@Composable
fun RecuperarClaveScreen(
    vm: RecuperarClaveViewModel = viewModel(),
    onCambiarClave: (String, String) -> Boolean,
    onVolver: () -> Unit
) {
    val ui by vm.ui.collectAsStateWithLifecycle()
    val contexto = LocalContext.current

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Recuperar contraseña", style = MaterialTheme.typography.headlineMedium)
        Text("Ingresa tu correo y elige una contraseña nueva")

        CampoFormulario(ui.correo, vm::onCorreoChange, "Correo", ui.errorCorreo, tipo = KeyboardType.Email)
        CampoFormulario(ui.clave, vm::onClaveChange, "Contraseña nueva", ui.errorClave, esClave = true)
        CampoFormulario(ui.confirmar, vm::onConfirmarChange, "Repetir contraseña", ui.errorConfirmar, esClave = true)
        ui.errorGeneral?.let { MensajeError(it) }

        Button(
            onClick = {
                if (vm.recuperar(onCambiarClave)) {
                    Toast.makeText(contexto, "Contraseña actualizada", Toast.LENGTH_SHORT).show()
                    onVolver()
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Cambiar contraseña") }
        TextButton(onClick = onVolver) { Text("Volver al login") }
    }
}

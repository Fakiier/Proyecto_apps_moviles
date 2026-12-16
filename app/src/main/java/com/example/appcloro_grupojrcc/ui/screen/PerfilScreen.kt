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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.appcloro_grupojrcc.ui.viewmodel.CloroViewModel
import com.example.appcloro_grupojrcc.ui.viewmodel.PerfilViewModel

@Composable
fun PerfilScreen(
    cloroVm: CloroViewModel,
    vm: PerfilViewModel = viewModel(),
    onVolver: () -> Unit
) {
    val usuario by cloroVm.usuario.collectAsStateWithLifecycle()
    val ui by vm.ui.collectAsStateWithLifecycle()
    val contexto = LocalContext.current

    // Al abrir la pantalla se carga el nombre actual
    LaunchedEffect(usuario) { usuario?.let { vm.cargar(it.nombre) } }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Mi perfil", style = MaterialTheme.typography.headlineMedium)
        Text("Correo: ${usuario?.correo ?: ""}")
        Text("Rol: ${usuario?.rol?.name ?: ""}")
        Text("Permisos: ${usuario?.descripcionPermisos() ?: ""}")

        CampoFormulario(ui.nombre, vm::onNombreChange, "Nombre", ui.errorNombre)
        Text("Deja la contraseña vacía si no quieres cambiarla")
        CampoFormulario(ui.clave, vm::onClaveChange, "Contraseña nueva", ui.errorClave, esClave = true)
        CampoFormulario(ui.confirmar, vm::onConfirmarChange, "Repetir contraseña", ui.errorConfirmar, esClave = true)

        Button(
            onClick = {
                if (vm.guardar(cloroVm::actualizarPerfil)) {
                    Toast.makeText(contexto, "Perfil actualizado", Toast.LENGTH_SHORT).show()
                    onVolver()
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Guardar cambios") }
        TextButton(onClick = onVolver) { Text("Volver") }
    }
}

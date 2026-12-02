package com.example.appcloro_grupojrcc.ui.screen

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.appcloro_grupojrcc.ui.viewmodel.GestionPuntosViewModel

@Composable
fun GestionPuntosScreen(vm: GestionPuntosViewModel = viewModel(), onVolver: () -> Unit = {}) {
    val puntos by vm.puntos.collectAsState()
    val mensaje by vm.mensaje.collectAsState()
    val ctx = LocalContext.current
    var idEditando by remember { mutableStateOf<Int?>(null) }
    var codigo by remember { mutableStateOf("") }
    var granja by remember { mutableStateOf("") }
    var nombre by remember { mutableStateOf("") }
    var tipo by remember { mutableStateOf("") }

    LaunchedEffect(Unit) { vm.cargar() }
    LaunchedEffect(mensaje) {
        mensaje?.let {
            Toast.makeText(ctx, it, Toast.LENGTH_SHORT).show()
            if (it == "Guardado") { idEditando = null; codigo = ""; granja = ""; nombre = ""; tipo = "" }
            vm.mensajeLeido()
        }
    }

    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            Button(onClick = onVolver) { Text("Volver") }
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(if (idEditando == null) "Nuevo punto" else "Editando #$idEditando")
                    OutlinedTextField(codigo, { codigo = it }, label = { Text("Código") })
                    OutlinedTextField(granja, { granja = it }, label = { Text("Granja") })
                    OutlinedTextField(nombre, { nombre = it }, label = { Text("Nombre") })
                    OutlinedTextField(tipo, { tipo = it }, label = { Text("Tipo") })
                    Button(onClick = { vm.guardar(idEditando, codigo, granja, nombre, tipo) }) {
                        Text(if (idEditando == null) "Crear" else "Guardar cambios")
                    }
                }
            }
        }
        items(puntos) { p ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    Text("${p.codigo} - ${p.nombre}")
                    Text("${p.granja} · ${p.tipo}")
                    Row {
                        TextButton(onClick = {
                            idEditando = p.id; codigo = p.codigo; granja = p.granja; nombre = p.nombre; tipo = p.tipo
                        }) { Text("Editar") }
                        TextButton(onClick = { p.id?.let { vm.eliminar(it) } }) { Text("Borrar") }
                    }
                }
            }
        }
    }
}
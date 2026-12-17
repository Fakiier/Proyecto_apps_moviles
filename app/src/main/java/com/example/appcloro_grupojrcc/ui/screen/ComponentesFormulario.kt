package com.example.appcloro_grupojrcc.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp

// Piezas comunes de los formularios (login, registro, recuperar contraseña y perfil)

@Composable
fun coloresCampos(): TextFieldColors = OutlinedTextFieldDefaults.colors(
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White,
    focusedLabelColor = Color.White,
    unfocusedLabelColor = Color(0xFFC5D3E8),
    focusedBorderColor = Color.White,
    unfocusedBorderColor = Color(0xFF8FA6C4),
    cursorColor = Color.White,
    focusedLeadingIconColor = Color.White,
    unfocusedLeadingIconColor = Color(0xFFC5D3E8),
    focusedTrailingIconColor = Color.White,
    unfocusedTrailingIconColor = Color(0xFFC5D3E8),
    errorTextColor = Color.White,
    errorLabelColor = Color(0xFFFFB4AB),
    errorBorderColor = Color(0xFFFFB4AB),
    errorLeadingIconColor = Color(0xFFFFB4AB),
    errorTrailingIconColor = Color(0xFFFFB4AB),
    errorCursorColor = Color(0xFFFFB4AB),
    errorSupportingTextColor = Color(0xFFFFB4AB)
)

@Composable
fun MensajeError(texto: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(Icons.Default.Warning, contentDescription = null, tint = Color(0xFFFFB4AB))
        Text(texto, color = Color(0xFFFFB4AB))
    }
}

// Campo de texto con su mensaje de error. esClave = true oculta lo que se escribe.
@Composable
fun CampoFormulario(
    valor: String,
    onCambio: (String) -> Unit,
    etiqueta: String,
    error: String?,
    esClave: Boolean = false,
    tipo: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        label = { Text(etiqueta) },
        isError = error != null,
        supportingText = { error?.let { MensajeError(it) } },
        singleLine = true,
        visualTransformation = if (esClave) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = if (esClave) KeyboardType.Password else tipo),
        colors = coloresCampos(),
        modifier = Modifier.fillMaxWidth()
    )
}

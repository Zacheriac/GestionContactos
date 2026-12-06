package com.example.gestioncontactos.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun DialogoServidor(
    urlActual: String,
    onProbar: (String, (String) -> Unit) -> Unit,
    onGuardar: (String) -> Boolean,
    onCerrar: () -> Unit
) {
    var url by remember { mutableStateOf(urlActual) }
    var estado by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text("Servidor REST") },
        text = {
            Column {
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it; estado = "" },
                    label = { Text("URL del servidor") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Emulador: http://10.0.2.2:8080\nCelular con Codespaces: https://…-8080.app.github.dev",
                    style = MaterialTheme.typography.bodySmall
                )
                if (estado.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    Text(estado, style = MaterialTheme.typography.bodyMedium)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (onGuardar(url)) onCerrar()
                else estado = "La URL debe empezar con http:// o https://"
            }) { Text("Guardar") }
        },
        dismissButton = {
            Row {
                TextButton(onClick = {
                    estado = "Probando..."
                    onProbar(url) { estado = it }
                }) { Text("Probar") }
                TextButton(onClick = onCerrar) { Text("Cancelar") }
            }
        }
    )
}

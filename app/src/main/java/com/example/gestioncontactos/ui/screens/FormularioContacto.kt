package com.example.gestioncontactos.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.gestioncontactos.data.Contacto
import com.example.gestioncontactos.data.ValidadorContacto

@Composable
fun FormularioContacto(
    inicial: Contacto?,
    onGuardar: (Contacto) -> Unit,
    onCancelar: () -> Unit,
    modifier: Modifier = Modifier,
    textoCancelar: String = "Cancelar"
) {
    var telefono by rememberSaveable(inicial?.id) { mutableStateOf(inicial?.telefono ?: "") }
    var nombre by rememberSaveable(inicial?.id) { mutableStateOf(inicial?.nombre ?: "") }
    var apellido by rememberSaveable(inicial?.id) { mutableStateOf(inicial?.apellido ?: "") }
    var correo by rememberSaveable(inicial?.id) { mutableStateOf(inicial?.correo ?: "") }
    var intentado by rememberSaveable(inicial?.id) { mutableStateOf(false) }

    val telefonoOk = ValidadorContacto.telefonoValido(telefono)
    val nombreOk = ValidadorContacto.textoValido(nombre)
    val apellidoOk = ValidadorContacto.textoValido(apellido)
    val correoOk = ValidadorContacto.correoValido(correo.trim())

    Column(
        modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            if (inicial == null) "Nuevo contacto" else "Editar contacto",
            style = MaterialTheme.typography.titleLarge
        )
        OutlinedTextField(
            value = telefono,
            onValueChange = { telefono = it.filter(Char::isDigit).take(9) },
            label = { Text("Teléfono (9 dígitos)") },
            isError = intentado && !telefonoOk,
            supportingText = {
                if (intentado && !telefonoOk) Text("Obligatorio: debe tener 9 dígitos")
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = nombre,
            onValueChange = { nombre = it.take(200) },
            label = { Text("Nombre") },
            isError = intentado && !nombreOk,
            supportingText = {
                if (intentado && !nombreOk) Text("Obligatorio (máx. 200 caracteres)")
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = apellido,
            onValueChange = { apellido = it.take(200) },
            label = { Text("Apellido") },
            isError = intentado && !apellidoOk,
            supportingText = {
                if (intentado && !apellidoOk) Text("Obligatorio (máx. 200 caracteres)")
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = correo,
            onValueChange = { correo = it },
            label = { Text("Correo electrónico") },
            isError = intentado && !correoOk,
            supportingText = {
                if (intentado && !correoOk) Text("Obligatorio. Formato: nombre@dominio.com")
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onCancelar) { Text(textoCancelar) }
            Button(onClick = {
                intentado = true
                if (telefonoOk && nombreOk && apellidoOk && correoOk) {
                    onGuardar(Contacto(inicial?.id ?: 0, telefono, nombre, apellido, correo))
                }
            }) { Text("Guardar") }
        }
    }
}
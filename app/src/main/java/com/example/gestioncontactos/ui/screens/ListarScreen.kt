package com.example.gestioncontactos.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.gestioncontactos.data.Contacto
import com.example.gestioncontactos.ui.ContactosViewModel
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search

@Composable
fun ListarScreen(vm: ContactosViewModel, modifier: Modifier = Modifier) {
    val contactos by vm.contactos.collectAsState()
    val busqueda by vm.busqueda.collectAsState()
    var seleccionados by remember { mutableStateOf(setOf<Int>()) }
    var confirmar by remember { mutableStateOf(false) }
    val cargando by vm.cargando.collectAsState()
    val marcados = contactos.filter { it.id in seleccionados }

    LaunchedEffect(Unit) { vm.recargar() }

    Column(modifier.padding(horizontal = 16.dp)) {
        CampoBusqueda(valor = busqueda, onCambio = vm::buscar)
        if (cargando) LinearProgressIndicator(Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("${contactos.size} contacto(s)", style = MaterialTheme.typography.bodyMedium)
            Button(
                onClick = { confirmar = true },
                enabled = marcados.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) { Text("Eliminar (${marcados.size})") }
        }
        EncabezadoGrilla()
        HorizontalDivider()
        LazyColumn {
            items(contactos, key = { it.id }) { contacto ->
                FilaContacto(
                    contacto = contacto,
                    seleccionado = contacto.id in seleccionados,
                    onClick = {
                        seleccionados = if (contacto.id in seleccionados)
                            seleccionados - contacto.id
                        else
                            seleccionados + contacto.id
                    }
                )
                HorizontalDivider()
            }
        }
    }

    if (confirmar) {
        AlertDialog(
            onDismissRequest = { confirmar = false },
            title = { Text("Confirmar eliminación") },
            text = {
                Text("¿Seguro que deseas eliminar ${marcados.size} contacto(s)? Esta acción no se puede deshacer.")
            },
            confirmButton = {
                TextButton(onClick = {
                    vm.eliminar(marcados)
                    seleccionados = emptySet()
                    confirmar = false
                }) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { confirmar = false }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
fun EncabezadoGrilla() {
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Spacer(Modifier.width(48.dp))
        Text("Teléfono", Modifier.weight(1.3f), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
        Text("Nombre", Modifier.weight(1f), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
        Text("Apellido", Modifier.weight(1f), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
        Text("Correo", Modifier.weight(1.8f), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
fun FilaContacto(
    contacto: Contacto,
    seleccionado: Boolean,
    onClick: () -> Unit,
    conCheckbox: Boolean = true
) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (conCheckbox) {
            Checkbox(checked = seleccionado, onCheckedChange = { onClick() })
        } else {
            Spacer(Modifier.width(48.dp))
        }
        Text(contacto.telefono, Modifier.weight(1.3f), style = MaterialTheme.typography.bodySmall)
        Text(contacto.nombre, Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
        Text(contacto.apellido, Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
        Text(contacto.correo, Modifier.weight(1.8f), style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
fun CampoBusqueda(valor: String, onCambio: (String) -> Unit, modifier: Modifier = Modifier) {
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        label = { Text("Buscar contacto") },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Buscar") },
        singleLine = true,
        modifier = modifier.fillMaxWidth()
    )
}
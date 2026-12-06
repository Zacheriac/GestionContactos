package com.example.gestioncontactos.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.gestioncontactos.data.Contacto
import com.example.gestioncontactos.ui.ContactosViewModel


@Composable
fun ActualizarScreen(vm: ContactosViewModel, modifier: Modifier = Modifier) {
    val contactos by vm.contactos.collectAsState()
    val busqueda by vm.busqueda.collectAsState()
    val cargando by vm.cargando.collectAsState()
    var elegido by remember { mutableStateOf<Contacto?>(null) }

    LaunchedEffect(Unit) { vm.recargar() }

    val contacto = elegido
    if (contacto != null) {
        FormularioContacto(
            inicial = contacto,
            onGuardar = { vm.guardar(it) { elegido = null } },
            onCancelar = { elegido = null },
            modifier = modifier
        )
    } else {
        Column(modifier.padding(horizontal = 16.dp)) {
            CampoBusqueda(valor = busqueda, onCambio = vm::buscar)
            if (cargando) LinearProgressIndicator(Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            Text("Toca un contacto para editarlo", style = MaterialTheme.typography.bodyMedium)
            EncabezadoGrilla()
            HorizontalDivider()
            LazyColumn {
                items(contactos, key = { it.id }) { c ->
                    FilaContacto(
                        contacto = c,
                        seleccionado = false,
                        conCheckbox = false,
                        onClick = { elegido = c }
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}
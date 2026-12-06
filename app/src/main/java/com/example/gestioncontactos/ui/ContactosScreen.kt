package com.example.gestioncontactos.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gestioncontactos.R
import com.example.gestioncontactos.ui.screens.ActualizarScreen
import com.example.gestioncontactos.ui.screens.BienvenidaScreen
import com.example.gestioncontactos.ui.screens.CrearScreen
import com.example.gestioncontactos.ui.screens.DialogoServidor
import com.example.gestioncontactos.ui.screens.ListarScreen

@Composable
fun ContactosScreen(vm: ContactosViewModel = viewModel()) {
    var enBienvenida by rememberSaveable { mutableStateOf(true) }

    if (enBienvenida) {
        BienvenidaScreen(onEntrar = { enBienvenida = false })
    } else {
        PantallaPrincipal(vm)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PantallaPrincipal(vm: ContactosViewModel) {
    val snackbarHostState = remember { SnackbarHostState() }
    var pestana by rememberSaveable { mutableIntStateOf(0) }
    var mostrarConfig by rememberSaveable { mutableStateOf(false) }
    val urlServidor by vm.urlServidor.collectAsState()

    LaunchedEffect(Unit) {
        vm.mensaje.collect { snackbarHostState.showSnackbar(it) }
    }

    val colores = NavigationBarItemDefaults.colors(
        selectedIconColor = Color(0xFF424242),
        unselectedIconColor = Color(0xFF9E9E9E),
        selectedTextColor = Color(0xFF424242),
        unselectedTextColor = Color(0xFF9E9E9E),
        indicatorColor = Color(0xFFE0E0E0)
    )

    if (mostrarConfig) {
        DialogoServidor(
            urlActual = urlServidor,
            onProbar = vm::probarConexion,
            onGuardar = vm::cambiarUrl,
            onCerrar = { mostrarConfig = false }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Gestión de contactos") },
                actions = {
                    IconButton(onClick = { mostrarConfig = true }) {
                        Icon(Icons.Default.Settings, contentDescription = "Servidor")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = pestana == 0,
                    onClick = { pestana = 0 },
                    icon = { Icon(Icons.Default.Person, contentDescription = "Contactos") },
                    label = { Text("Contactos") },
                    colors = colores
                )
                NavigationBarItem(
                    selected = pestana == 1,
                    onClick = { pestana = 1 },
                    icon = { Icon(Icons.Default.Add, contentDescription = "Crear") },
                    label = { Text("Crear") },
                    colors = colores
                )
                NavigationBarItem(
                    selected = pestana == 2,
                    onClick = { pestana = 2 },
                    icon = {
                        Icon(
                            painterResource(R.drawable.ic_edit_square),
                            contentDescription = "Actualizar"
                        )
                    },
                    label = { Text("Actualizar") },
                    colors = colores
                )
            }
        }
    ) { padding ->
        when (pestana) {
            0 -> ListarScreen(vm, Modifier.padding(padding))
            1 -> CrearScreen(vm, Modifier.padding(padding))
            2 -> ActualizarScreen(vm, Modifier.padding(padding))
        }
    }
}
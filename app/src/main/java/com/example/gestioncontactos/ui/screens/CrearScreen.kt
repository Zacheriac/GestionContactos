package com.example.gestioncontactos.ui.screens

import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.gestioncontactos.ui.ContactosViewModel

@Composable
fun CrearScreen(vm: ContactosViewModel, modifier: Modifier = Modifier) {
    var reinicio by remember { mutableIntStateOf(0) }

    key(reinicio) {
        FormularioContacto(
            inicial = null,
            onGuardar = { vm.guardar(it) { reinicio++ } },
            onCancelar = { reinicio++ },
            textoCancelar = "Limpiar",
            modifier = modifier
        )
    }
}
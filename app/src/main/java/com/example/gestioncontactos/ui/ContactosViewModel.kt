package com.example.gestioncontactos.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.gestioncontactos.data.AppDatabase
import com.example.gestioncontactos.data.Contacto
import com.example.gestioncontactos.data.ValidadorContacto
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ContactosViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = AppDatabase.obtener(application).contactoDao()

    private val _busqueda = MutableStateFlow("")
    val busqueda: StateFlow<String> = _busqueda.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val contactos: StateFlow<List<Contacto>> = _busqueda
        .flatMapLatest { dao.buscar(it.trim()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _mensaje = MutableSharedFlow<String>()
    val mensaje: SharedFlow<String> = _mensaje.asSharedFlow()

    fun buscar(texto: String) {
        _busqueda.value = texto
    }

    fun guardar(contacto: Contacto, alTerminar: () -> Unit) {
        viewModelScope.launch {
            val c = contacto.copy(
                telefono = contacto.telefono.trim(),
                nombre = contacto.nombre.trim(),
                apellido = contacto.apellido.trim(),
                correo = contacto.correo.trim()
            )
            val errores = ValidadorContacto.validar(c.telefono, c.nombre, c.apellido, c.correo)
            if (errores.isNotEmpty()) {
                _mensaje.emit(errores.first())
                return@launch
            }
            if (dao.contarTelefono(c.telefono, c.id) > 0) {
                _mensaje.emit("Ya existe un contacto con ese teléfono")
                return@launch
            }
            try {
                if (c.id == 0) dao.insertar(c) else dao.actualizar(c)

                val guardado = dao.obtenerPorTelefono(c.telefono)
                val confirmado = guardado != null &&
                        (c.id == 0 || guardado.id == c.id) &&
                        guardado.nombre == c.nombre &&
                        guardado.apellido == c.apellido &&
                        guardado.correo == c.correo

                if (confirmado) {
                    _mensaje.emit("Contacto guardado.")
                    alTerminar()
                } else {
                    _mensaje.emit("Error: no se pudo confirmar el registro.")
                }
            } catch (e: Exception) {
                _mensaje.emit("Error al guardar: ${e.message}")
            }
        }
    }
    fun eliminar(lista: List<Contacto>) {
        viewModelScope.launch {
            try {
                dao.eliminar(lista)
                _mensaje.emit("Contacto(s) eliminado(s)")
            } catch (e: Exception) {
                _mensaje.emit("Error al eliminar: ${e.message}")
            }
        }
    }
}
package com.example.gestioncontactos.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.gestioncontactos.api.ContactoApi
import com.example.gestioncontactos.data.Contacto
import com.example.gestioncontactos.data.UrlServidor
import com.example.gestioncontactos.data.ValidadorContacto
import com.example.gestioncontactos.tool.Resultado
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.launch

class ContactosViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("config_servidor", Context.MODE_PRIVATE)

    private val _urlServidor = MutableStateFlow(
        prefs.getString("url", UrlServidor.POR_DEFECTO) ?: UrlServidor.POR_DEFECTO
    )
    val urlServidor: StateFlow<String> = _urlServidor.asStateFlow()

    private val api = ContactoApi { _urlServidor.value }

    private val _busqueda = MutableStateFlow("")
    val busqueda: StateFlow<String> = _busqueda.asStateFlow()

    private val _contactos = MutableStateFlow<List<Contacto>>(emptyList())
    val contactos: StateFlow<List<Contacto>> = _contactos.asStateFlow()

    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando.asStateFlow()

    private val _mensaje = MutableSharedFlow<String>()
    val mensaje: SharedFlow<String> = _mensaje.asSharedFlow()

    init {
        observarBusqueda()
    }

    /** Cada cambio del campo de busqueda consulta al servidor (con una pequena espera para no saturarlo). */
    @OptIn(FlowPreview::class)
    private fun observarBusqueda() {
        viewModelScope.launch {
            _busqueda.debounce(300).collectLatest { cargar(it) }
        }
    }

    private suspend fun cargar(texto: String) {
        _cargando.value = true
        try {
            when (val r = api.listar(texto.trim())) {
                is Resultado.Exito -> _contactos.value = r.data
                is Resultado.Error -> _mensaje.emit(r.mensaje)
            }
        } finally {
            _cargando.value = false
        }
    }

    fun recargar() {
        viewModelScope.launch { cargar(_busqueda.value) }
    }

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
            val resultado = if (c.id == 0) api.crear(c) else api.actualizar(c)
            when (resultado) {
                is Resultado.Exito -> {
                    // El servidor devuelve el registro leido de nuevo desde SQLite: se compara para confirmar.
                    val g = resultado.data
                    val confirmado = g.id > 0 &&
                            (c.id == 0 || g.id == c.id) &&
                            g.telefono == c.telefono &&
                            g.nombre == c.nombre &&
                            g.apellido == c.apellido &&
                            g.correo == c.correo
                    if (confirmado) {
                        _mensaje.emit("Contacto guardado en el servidor.")
                        cargar(_busqueda.value)
                        alTerminar()
                    } else {
                        _mensaje.emit("Error: no se pudo confirmar el registro.")
                    }
                }
                is Resultado.Error -> _mensaje.emit(resultado.mensaje)
            }
        }
    }

    fun eliminar(lista: List<Contacto>) {
        viewModelScope.launch {
            when (val r = api.eliminar(lista.map { it.id })) {
                is Resultado.Exito -> {
                    _mensaje.emit("${r.data} contacto(s) eliminado(s)")
                    cargar(_busqueda.value)
                }
                is Resultado.Error -> _mensaje.emit(r.mensaje)
            }
        }
    }

    /** Guarda la direccion del servidor. Retorna false si la URL no es valida. */
    fun cambiarUrl(texto: String): Boolean {
        val url = UrlServidor.normalizar(texto) ?: return false
        prefs.edit().putString("url", url).apply()
        _urlServidor.value = url
        recargar()
        return true
    }

    fun probarConexion(texto: String, onResultado: (String) -> Unit) {
        val url = UrlServidor.normalizar(texto)
        if (url == null) {
            onResultado("La URL debe empezar con http:// o https://")
            return
        }
        viewModelScope.launch {
            when (val r = api.probar(url)) {
                is Resultado.Exito -> onResultado("Conexión correcta: ${r.data}")
                is Resultado.Error -> onResultado(r.mensaje)
            }
        }
    }
}

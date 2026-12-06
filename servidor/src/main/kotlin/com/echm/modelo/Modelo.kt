package com.echm.modelo

import kotlinx.serialization.Serializable

/** Entrada de la API (crear / actualizar). Los campos faltantes llegan vacios y se validan en el servicio. */
@Serializable
data class ContactoRequest(
    val telefono: String = "",
    val nombre: String = "",
    val apellido: String = "",
    val correo: String = ""
)

/** Salida de la API. Misma estructura que Contacto en la app Android. */
@Serializable
data class ContactoResponse(
    val id: Int,
    val telefono: String,
    val nombre: String,
    val apellido: String,
    val correo: String
)

/** Eliminacion de varios contactos a la vez (seleccion multiple en la grilla). */
@Serializable
data class EliminarRequest(val ids: List<Int> = emptyList())

@Serializable
data class EliminarResponse(val eliminados: Int)

@Serializable
data class MensajeResponse(val mensaje: String)

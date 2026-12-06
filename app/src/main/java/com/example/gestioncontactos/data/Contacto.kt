package com.example.gestioncontactos.data

/** Entidad Contacto. Ahora se persiste en el servidor (REST API), ya no en Room. */
data class Contacto(
    val id: Int = 0,
    val telefono: String,
    val nombre: String,
    val apellido: String,
    val correo: String
)

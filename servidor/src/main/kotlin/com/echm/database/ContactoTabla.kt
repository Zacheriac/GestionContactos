package com.echm.database

import org.jetbrains.exposed.sql.Table

/**
 * Tabla "contactos": misma estructura que la entidad Contacto de la app GestionContactos.
 * El telefono es unico (indice de busqueda y de validacion).
 */
object ContactoTabla : Table("contactos") {
    val id = integer("id").autoIncrement()
    val telefono = varchar("telefono", 9).uniqueIndex()
    val nombre = varchar("nombre", 200)
    val apellido = varchar("apellido", 200)
    val correo = varchar("correo", 320)

    override val primaryKey = PrimaryKey(id)
}

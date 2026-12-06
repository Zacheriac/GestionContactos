package com.echm.repositorio

import com.echm.database.ContactoTabla
import com.echm.modelo.ContactoRequest
import com.echm.modelo.ContactoResponse
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.deleteWhere
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.select
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction
import org.jetbrains.exposed.sql.update

/** Proveedor de datos: todos los procedimientos que leen y escriben en SQLite. */
class ContactoRepositorio {

    private fun aResponse(fila: ResultRow) = ContactoResponse(
        id = fila[ContactoTabla.id],
        telefono = fila[ContactoTabla.telefono],
        nombre = fila[ContactoTabla.nombre],
        apellido = fila[ContactoTabla.apellido],
        correo = fila[ContactoTabla.correo]
    )

    /** Sin texto: todos los contactos. Con texto: coincidencia aproximada en cualquier campo. */
    fun listar(texto: String): List<ContactoResponse> {
        val todos = transaction {
            ContactoTabla.selectAll().map { aResponse(it) }
        }
        val t = texto.trim()
        val filtrados = if (t.isEmpty()) todos else todos.filter {
            it.telefono.contains(t, ignoreCase = true) ||
                it.nombre.contains(t, ignoreCase = true) ||
                it.apellido.contains(t, ignoreCase = true) ||
                it.correo.contains(t, ignoreCase = true)
        }
        return filtrados.sortedBy { it.nombre.lowercase() }
    }

    fun obtenerPorId(id: Int): ContactoResponse? = transaction {
        ContactoTabla.select { ContactoTabla.id eq id }.map { aResponse(it) }.singleOrNull()
    }

    fun obtenerPorTelefono(telefono: String): ContactoResponse? = transaction {
        ContactoTabla.select { ContactoTabla.telefono eq telefono }.map { aResponse(it) }.singleOrNull()
    }

    /** Inserta y devuelve el registro leido de nuevo desde la base (confirma la grabacion). */
    fun adicionar(c: ContactoRequest): ContactoResponse = transaction {
        val nuevoId = ContactoTabla.insert {
            it[ContactoTabla.telefono] = c.telefono
            it[ContactoTabla.nombre] = c.nombre
            it[ContactoTabla.apellido] = c.apellido
            it[ContactoTabla.correo] = c.correo
        }[ContactoTabla.id]
        ContactoTabla.select { ContactoTabla.id eq nuevoId }.map { aResponse(it) }.single()
    }

    /** Retorna true si se actualizo al menos un registro. */
    fun actualizar(id: Int, c: ContactoRequest): Boolean = transaction {
        val filas = ContactoTabla.update({ ContactoTabla.id eq id }) {
            it[ContactoTabla.telefono] = c.telefono
            it[ContactoTabla.nombre] = c.nombre
            it[ContactoTabla.apellido] = c.apellido
            it[ContactoTabla.correo] = c.correo
        }
        filas > 0
    }

    /** Elimina varios contactos en una sola transaccion. Retorna cuantos se eliminaron. */
    fun eliminar(ids: List<Int>): Int = transaction {
        var total = 0
        for (unId in ids.distinct()) {
            total += ContactoTabla.deleteWhere { ContactoTabla.id eq unId }
        }
        total
    }
}

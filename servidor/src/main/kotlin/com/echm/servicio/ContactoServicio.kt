package com.echm.servicio

import com.echm.modelo.ContactoRequest
import com.echm.modelo.ContactoResponse
import com.echm.repositorio.ContactoRepositorio
import io.ktor.http.HttpStatusCode

/** Capa intermedia entre Routing y Repositorio: valida los datos de llegada. */
class ContactoServicio(private val repo: ContactoRepositorio = ContactoRepositorio()) {

    private fun limpiar(r: ContactoRequest) = ContactoRequest(
        telefono = r.telefono.trim(),
        nombre = r.nombre.trim(),
        apellido = r.apellido.trim(),
        correo = r.correo.trim()
    )

    fun listar(texto: String): List<ContactoResponse> = repo.listar(texto)

    fun obtener(id: Int): Resultado<ContactoResponse> {
        val c = repo.obtenerPorId(id)
        return if (c == null) Resultado.Error(HttpStatusCode.NotFound, "Contacto no encontrado")
        else Resultado.Exito(c)
    }

    fun crear(req: ContactoRequest): Resultado<ContactoResponse> {
        val c = limpiar(req)
        val errores = ValidadorContacto.validar(c.telefono, c.nombre, c.apellido, c.correo)
        if (errores.isNotEmpty()) return Resultado.Error(HttpStatusCode.BadRequest, errores.first())

        if (repo.obtenerPorTelefono(c.telefono) != null) {
            return Resultado.Error(HttpStatusCode.Conflict, "Ya existe un contacto con ese teléfono")
        }
        return try {
            Resultado.Exito(repo.adicionar(c))
        } catch (e: Exception) {
            Resultado.Error(HttpStatusCode.InternalServerError, "Error al guardar: ${e.message}")
        }
    }

    fun actualizar(id: Int, req: ContactoRequest): Resultado<ContactoResponse> {
        val c = limpiar(req)
        val errores = ValidadorContacto.validar(c.telefono, c.nombre, c.apellido, c.correo)
        if (errores.isNotEmpty()) return Resultado.Error(HttpStatusCode.BadRequest, errores.first())

        if (repo.obtenerPorId(id) == null) {
            return Resultado.Error(HttpStatusCode.NotFound, "Contacto no encontrado")
        }
        val conMismoTelefono = repo.obtenerPorTelefono(c.telefono)
        if (conMismoTelefono != null && conMismoTelefono.id != id) {
            return Resultado.Error(HttpStatusCode.Conflict, "Ya existe un contacto con ese teléfono")
        }
        return try {
            repo.actualizar(id, c)
            val guardado = repo.obtenerPorId(id)
                ?: return Resultado.Error(HttpStatusCode.InternalServerError, "No se pudo confirmar la actualización")
            Resultado.Exito(guardado)
        } catch (e: Exception) {
            Resultado.Error(HttpStatusCode.InternalServerError, "Error al actualizar: ${e.message}")
        }
    }

    fun eliminar(ids: List<Int>): Resultado<Int> {
        if (ids.isEmpty()) return Resultado.Error(HttpStatusCode.BadRequest, "Indique al menos un contacto")
        return try {
            Resultado.Exito(repo.eliminar(ids))
        } catch (e: Exception) {
            Resultado.Error(HttpStatusCode.InternalServerError, "Error al eliminar: ${e.message}")
        }
    }
}

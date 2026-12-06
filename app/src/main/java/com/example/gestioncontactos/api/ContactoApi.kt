package com.example.gestioncontactos.api

import com.example.gestioncontactos.data.Contacto
import com.example.gestioncontactos.tool.Resultado
import com.google.gson.Gson
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import kotlinx.coroutines.CancellationException

/** Cuerpo que se envia al servidor (sin id). */
data class ContactoRequest(
    val telefono: String,
    val nombre: String,
    val apellido: String,
    val correo: String
)

data class EliminarRequest(val ids: List<Int>)
data class EliminarResponse(val eliminados: Int)
data class MensajeResponse(val mensaje: String? = null)

/**
 * Consume la API REST del servidor Ktor.
 * urlBase se lee en cada llamada, asi se puede cambiar la direccion del servidor desde la app.
 */
class ContactoApi(private val urlBase: () -> String) {
    private val client = HttpClienteFormat.client
    private val gson = Gson()

    private fun Contacto.aRequest() = ContactoRequest(telefono, nombre, apellido, correo)

    private suspend fun mensajeDe(r: HttpResponse): String {
        val texto = try { r.bodyAsText() } catch (e: Exception) { "" }
        val mensaje = try { gson.fromJson(texto, MensajeResponse::class.java)?.mensaje } catch (e: Exception) { null }
        return mensaje ?: "El servidor respondió con error ${r.status.value}"
    }

    private suspend fun <T> llamar(bloque: suspend () -> Resultado<T>): Resultado<T> =
        try {
            bloque()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Resultado.Error("No se pudo conectar con el servidor: ${e.message ?: e.javaClass.simpleName}")
        }

    /** Texto vacio = todos los contactos; con texto = coincidencia aproximada (lo resuelve el servidor). */
    suspend fun listar(texto: String): Resultado<List<Contacto>> = llamar {
        val r = client.get("${urlBase()}/contactos") { parameter("q", texto) }
        if (r.status.isSuccess()) Resultado.Exito(r.body<List<Contacto>>()) else Resultado.Error(mensajeDe(r))
    }

    suspend fun crear(c: Contacto): Resultado<Contacto> = llamar {
        val r = client.post("${urlBase()}/contactos") {
            contentType(ContentType.Application.Json)
            setBody(c.aRequest())
        }
        if (r.status.isSuccess()) Resultado.Exito(r.body<Contacto>()) else Resultado.Error(mensajeDe(r))
    }

    suspend fun actualizar(c: Contacto): Resultado<Contacto> = llamar {
        val r = client.put("${urlBase()}/contactos/${c.id}") {
            contentType(ContentType.Application.Json)
            setBody(c.aRequest())
        }
        if (r.status.isSuccess()) Resultado.Exito(r.body<Contacto>()) else Resultado.Error(mensajeDe(r))
    }

    suspend fun eliminar(ids: List<Int>): Resultado<Int> = llamar {
        val r = client.post("${urlBase()}/contactos/eliminar") {
            contentType(ContentType.Application.Json)
            setBody(EliminarRequest(ids))
        }
        if (r.status.isSuccess()) Resultado.Exito(r.body<EliminarResponse>().eliminados) else Resultado.Error(mensajeDe(r))
    }

    /** Prueba una URL concreta (la que se esta escribiendo en el dialogo, aun no guardada). */
    suspend fun probar(url: String): Resultado<String> = llamar {
        val r = client.get("$url/")
        if (r.status.isSuccess()) Resultado.Exito(r.bodyAsText()) else Resultado.Error(mensajeDe(r))
    }
}

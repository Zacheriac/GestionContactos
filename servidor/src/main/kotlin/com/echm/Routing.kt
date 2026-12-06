package com.echm

import com.echm.modelo.ContactoRequest
import com.echm.modelo.EliminarRequest
import com.echm.modelo.EliminarResponse
import com.echm.modelo.MensajeResponse
import com.echm.servicio.ContactoServicio
import com.echm.servicio.Resultado
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.*
import io.ktor.server.request.receive
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.coroutines.CancellationException

/** Lee el cuerpo JSON; si esta mal formado retorna null (se responde 400). */
private suspend inline fun <reified T : Any> ApplicationCall.recibirOrNull(): T? =
    try {
        receive<T>()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        null
    }

fun Application.configureRouting() {
    val servicio = ContactoServicio()

    routing {
        get("/") {
            call.respondText("Servidor Ktor - Gestión de Contactos: OK")
        }

        route("/contactos") {

            // GET /contactos?q=texto  -> sin q retorna todos; con q, coincidencia aproximada
            get {
                val q = call.request.queryParameters["q"] ?: ""
                call.respond(servicio.listar(q))
            }

            get("/{id}") {
                val id = call.parameters["id"]?.toIntOrNull()
                if (id == null) {
                    call.respond(HttpStatusCode.BadRequest, MensajeResponse("Id inválido"))
                    return@get
                }
                when (val r = servicio.obtener(id)) {
                    is Resultado.Exito -> call.respond(r.data)
                    is Resultado.Error -> call.respond(r.codigo, MensajeResponse(r.mensaje))
                }
            }

            post {
                val req = call.recibirOrNull<ContactoRequest>()
                if (req == null) {
                    call.respond(HttpStatusCode.BadRequest, MensajeResponse("JSON inválido"))
                    return@post
                }
                when (val r = servicio.crear(req)) {
                    is Resultado.Exito -> call.respond(HttpStatusCode.Created, r.data)
                    is Resultado.Error -> call.respond(r.codigo, MensajeResponse(r.mensaje))
                }
            }

            put("/{id}") {
                val id = call.parameters["id"]?.toIntOrNull()
                if (id == null) {
                    call.respond(HttpStatusCode.BadRequest, MensajeResponse("Id inválido"))
                    return@put
                }
                val req = call.recibirOrNull<ContactoRequest>()
                if (req == null) {
                    call.respond(HttpStatusCode.BadRequest, MensajeResponse("JSON inválido"))
                    return@put
                }
                when (val r = servicio.actualizar(id, req)) {
                    is Resultado.Exito -> call.respond(HttpStatusCode.OK, r.data)
                    is Resultado.Error -> call.respond(r.codigo, MensajeResponse(r.mensaje))
                }
            }

            // Eliminacion de varios contactos: POST /contactos/eliminar  {"ids":[1,2,3]}
            post("/eliminar") {
                val req = call.recibirOrNull<EliminarRequest>()
                if (req == null) {
                    call.respond(HttpStatusCode.BadRequest, MensajeResponse("JSON inválido"))
                    return@post
                }
                when (val r = servicio.eliminar(req.ids)) {
                    is Resultado.Exito -> call.respond(HttpStatusCode.OK, EliminarResponse(r.data))
                    is Resultado.Error -> call.respond(r.codigo, MensajeResponse(r.mensaje))
                }
            }

            delete("/{id}") {
                val id = call.parameters["id"]?.toIntOrNull()
                if (id == null) {
                    call.respond(HttpStatusCode.BadRequest, MensajeResponse("Id inválido"))
                    return@delete
                }
                when (val r = servicio.eliminar(listOf(id))) {
                    is Resultado.Exito ->
                        if (r.data > 0) call.respond(HttpStatusCode.OK, EliminarResponse(r.data))
                        else call.respond(HttpStatusCode.NotFound, MensajeResponse("Contacto no encontrado"))
                    is Resultado.Error -> call.respond(r.codigo, MensajeResponse(r.mensaje))
                }
            }
        }
    }
}

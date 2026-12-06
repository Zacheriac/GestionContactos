package com.echm.servicio

import io.ktor.http.HttpStatusCode

sealed class Resultado<out T> {
    data class Exito<T>(val data: T) : Resultado<T>()
    data class Error(val codigo: HttpStatusCode, val mensaje: String) : Resultado<Nothing>()
}

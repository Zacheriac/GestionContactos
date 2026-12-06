package com.example.gestioncontactos.tool

/** Resultado estructurado de una llamada al servidor (ver Bitacora Ktor, paquete tool). */
sealed class Resultado<out T> {
    data class Exito<T>(val data: T) : Resultado<T>()
    data class Error(val mensaje: String) : Resultado<Nothing>()
}

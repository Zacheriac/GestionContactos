package com.example.gestioncontactos.data

object UrlServidor {
    /** 10.0.2.2 es el "localhost" de la PC visto desde el emulador de Android. */
    const val POR_DEFECTO = "http://10.0.2.2:8080"

    /** Retorna la URL sin "/" final, o null si no empieza con http:// o https://. */
    fun normalizar(texto: String): String? {
        val t = texto.trim().trimEnd('/')
        if (!(t.startsWith("http://") || t.startsWith("https://"))) return null
        if (t.substringAfter("://").isBlank()) return null
        return t
    }
}

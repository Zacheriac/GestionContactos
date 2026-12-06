package com.example.gestioncontactos

import com.example.gestioncontactos.data.UrlServidor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class UrlServidorTest {
    @Test
    fun quita_la_barra_final_y_los_espacios() {
        assertEquals("https://abc-8080.app.github.dev", UrlServidor.normalizar("  https://abc-8080.app.github.dev/ "))
    }

    @Test
    fun acepta_http_con_ip_y_puerto() {
        assertEquals("http://192.168.1.5:8080", UrlServidor.normalizar("http://192.168.1.5:8080"))
    }

    @Test
    fun rechaza_urls_sin_esquema_o_vacias() {
        assertNull(UrlServidor.normalizar("192.168.1.5:8080"))
        assertNull(UrlServidor.normalizar("http://"))
        assertNull(UrlServidor.normalizar(""))
    }
}

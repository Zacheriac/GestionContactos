package com.echm.servicio

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ValidadorContactoTest {
    @Test
    fun telefono_9_digitos() {
        assertTrue(ValidadorContacto.telefonoValido("987654321"))
        assertFalse(ValidadorContacto.telefonoValido("12345678"))
        assertFalse(ValidadorContacto.telefonoValido("98765432a"))
    }

    @Test
    fun correo_formato() {
        assertTrue(ValidadorContacto.correoValido("ana@unmsm.edu.pe"))
        assertFalse(ValidadorContacto.correoValido("ana@dominio"))
    }

    @Test
    fun texto_hasta_200() {
        assertTrue(ValidadorContacto.textoValido("a".repeat(200)))
        assertFalse(ValidadorContacto.textoValido("a".repeat(201)))
        assertFalse(ValidadorContacto.textoValido("  "))
    }

    @Test
    fun validar_cuenta_errores() {
        assertEquals(0, ValidadorContacto.validar("987654321", "Ana", "Pérez", "ana@x.com").size)
        assertEquals(3, ValidadorContacto.validar("123", "", "Pérez", "ana@").size)
    }
}

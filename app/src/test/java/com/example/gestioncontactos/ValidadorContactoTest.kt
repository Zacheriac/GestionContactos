package com.example.gestioncontactos

import com.example.gestioncontactos.data.ValidadorContacto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidadorContactoTest {

    @Test
    fun telefono_de_9_digitos_es_valido() {
        assertTrue(ValidadorContacto.telefonoValido("987654321"))
    }

    @Test
    fun telefono_con_menos_o_mas_de_9_digitos_es_invalido() {
        assertFalse(ValidadorContacto.telefonoValido("12345678"))
        assertFalse(ValidadorContacto.telefonoValido("1234567890"))
    }

    @Test
    fun telefono_con_letras_es_invalido() {
        assertFalse(ValidadorContacto.telefonoValido("98765432a"))
    }

    @Test
    fun correo_con_formato_correcto_es_valido() {
        assertTrue(ValidadorContacto.correoValido("ana@unmsm.edu.pe"))
    }

    @Test
    fun correo_incompleto_es_invalido() {
        assertFalse(ValidadorContacto.correoValido("ana"))
        assertFalse(ValidadorContacto.correoValido("ana@"))
        assertFalse(ValidadorContacto.correoValido("ana@dominio"))
    }

    @Test
    fun texto_en_blanco_es_invalido() {
        assertFalse(ValidadorContacto.textoValido(""))
        assertFalse(ValidadorContacto.textoValido("   "))
    }

    @Test
    fun texto_acepta_hasta_200_caracteres() {
        assertTrue(ValidadorContacto.textoValido("a".repeat(200)))
        assertFalse(ValidadorContacto.textoValido("a".repeat(201)))
    }

    @Test
    fun validar_devuelve_lista_vacia_si_todo_es_correcto() {
        val errores = ValidadorContacto.validar("987654321", "Ana", "Pérez", "ana@unmsm.edu.pe")
        assertTrue(errores.isEmpty())
    }

    @Test
    fun validar_devuelve_un_error_por_cada_campo_invalido() {
        val errores = ValidadorContacto.validar("123", "", "Pérez", "ana@")
        assertEquals(3, errores.size)
    }
}
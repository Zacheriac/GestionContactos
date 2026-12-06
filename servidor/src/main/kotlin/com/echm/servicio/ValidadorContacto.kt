package com.echm.servicio

/** Reglas no funcionales de la hoja de requerimientos. Se repiten en el servidor (nunca confiar solo en el cliente). */
object ValidadorContacto {
    private val regexCorreo = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")

    fun telefonoValido(telefono: String) =
        telefono.length == 9 && telefono.all { it.isDigit() }

    fun correoValido(correo: String) = regexCorreo.matches(correo)

    fun textoValido(texto: String) = texto.isNotBlank() && texto.length <= 200

    fun validar(telefono: String, nombre: String, apellido: String, correo: String): List<String> =
        buildList {
            if (!telefonoValido(telefono)) add("El teléfono debe tener 9 dígitos")
            if (!textoValido(nombre)) add("El nombre es obligatorio (máx. 200 caracteres)")
            if (!textoValido(apellido)) add("El apellido es obligatorio (máx. 200 caracteres)")
            if (!correoValido(correo)) add("El correo no tiene un formato válido")
        }
}

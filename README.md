# Gestión de Contactos (Android, Kotlin)

Laboratorio de Desarrollo de Sistemas Móviles — UNMSM, EP Ingeniería de Sistemas.

Sistema móvil para registrar, consultar, actualizar y eliminar contactos.
Tecnologías: Kotlin, Jetpack Compose, Material 3, Room (SQLite), ViewModel + Flow.

## Cumplimiento de la hoja de requerimientos

| # | Requerimiento | Dónde está |
|---|---------------|-----------|
| RF1 | Crear contactos | `CrearScreen`, `ContactosViewModel.guardar` |
| RF2 | Actualizar con grilla de selección | `ActualizarScreen` |
| RF3 | Eliminar varios contactos desde una grilla | `ListarScreen` (checkbox) |
| RF4 | Búsqueda con resultados en grilla | `ContactoDao.buscar`, `CampoBusqueda` |
| RF5 | Validar creación (sin vacíos, teléfono único) | `ValidadorContacto`, `contarTelefono` |
| RF6 | Validar actualización (teléfono no repetido) | `contarTelefono(telefono, excluirId)` |
| RF7 | Confirmar que se grabó en SQLite | relectura con `obtenerPorTelefono` |
| RF8 | Informar errores | Snackbar con el mensaje |
| RF9 | Confirmar eliminación | `AlertDialog` |
| RNF1-4 | Campos requeridos, correo, 9 dígitos, 200 caracteres | `ValidadorContacto` + `FormularioContacto` |
| RNF5 | Búsqueda vacía = todos; con texto = coincidencia aproximada | `LIKE '%' \|\| :texto \|\| '%'` |
| RNF6 | Compose + Material 3 + Room + Kotlin | `app/build.gradle.kts` |

## Compilar sin Android Studio

Cada `push` a GitHub ejecuta el workflow **Compilar APK** (pestaña *Actions*):
corre las pruebas unitarias y genera el APK como artefacto descargable
(`GestionContactos-debug-apk`). Ese APK se instala en cualquier celular Android.

Local (si se tiene JDK y Android SDK): `./gradlew assembleDebug`

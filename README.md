# Gestión de Contactos (Android, Kotlin)

Laboratorio de Desarrollo de Sistemas Móviles — UNMSM, EP Ingeniería de Sistemas.

Sistema móvil para registrar, consultar, actualizar y eliminar contactos.
Tecnologías: Kotlin, Jetpack Compose, Material 3, ViewModel + Flow, **cliente Ktor** (REST).

**Versión 2 (REST API):** la persistencia ya no usa Room. La app es cliente del servidor Ktor de la
carpeta [`servidor/`](servidor/README.md) (SQLite en el servidor). La dirección del servidor se cambia
desde el engranaje de la barra superior de la app (con botón *Probar*).

## Cumplimiento de la hoja de requerimientos

| # | Requerimiento | Dónde está |
|---|---------------|-----------|
| RF1 | Crear contactos | `CrearScreen`, `ContactosViewModel.guardar` |
| RF2 | Actualizar con grilla de selección | `ActualizarScreen` |
| RF3 | Eliminar varios contactos desde una grilla | `ListarScreen` (checkbox) |
| RF4 | Búsqueda con resultados en grilla | `GET /contactos?q=`, `CampoBusqueda` |
| RF5 | Validar creación (sin vacíos, teléfono único) | `ValidadorContacto` (app y servidor), 409 si el teléfono existe |
| RF6 | Validar actualización (teléfono no repetido) | `ContactoServicio.actualizar` (servidor) |
| RF7 | Confirmar que se grabó en SQLite | el servidor relee el registro y la app lo compara |
| RF8 | Informar errores | Snackbar con el mensaje |
| RF9 | Confirmar eliminación | `AlertDialog` |
| RNF1-4 | Campos requeridos, correo, 9 dígitos, 200 caracteres | `ValidadorContacto` + `FormularioContacto` |
| RNF5 | Búsqueda vacía = todos; con texto = coincidencia aproximada | `ContactoRepositorio.listar` |
| RNF6 | Compose + Material 3 + Kotlin (+ Ktor client en la versión REST) | `app/build.gradle.kts` |

## Compilar sin Android Studio

Cada `push` a GitHub ejecuta el workflow (pestaña *Actions*): corre las pruebas, genera el APK
(`GestionContactos-debug-apk`) y compila el servidor (`servidor-contactos-jar`), probándolo con
llamadas reales a la API. Ese APK se instala en cualquier celular Android.

Local (si se tiene JDK y Android SDK): `./gradlew assembleDebug`

## Probar desde el celular (sin Android Studio)

1. Instalar el APK descargado de *Actions*.
2. En GitHub: **Code → Codespaces → Create codespace on main**. En su terminal:
   `cd servidor && ./gradlew run`
3. Pestaña **Ports**: puerto 8080 → clic derecho → *Port Visibility* → **Public**. Copiar la dirección
   (`https://…-8080.app.github.dev`).
4. En la app: engranaje → pegar la dirección → **Probar** → **Guardar**.

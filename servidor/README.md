# Servidor Ktor - Gestión de Contactos

Servidor REST (Ktor + Exposed + SQLite) ajustado a la entidad `Contacto` de la app GestionContactos.
Estructura del proyecto del profesor (Bitácora Ktor 1): `database`, `modelo`, `repositorio`, más una
capa `servicio` entre Routing y Repositorio (recomendada en la bitácora para validar los datos).

Ejecutar: `./gradlew run`  (o `./gradlew buildFatJar` y `java -jar build/libs/servidor-contactos-all.jar`)
Puerto: 8080.

| Método | Ruta | Descripción | Respuestas |
|--------|------|-------------|-----------|
| GET | `/` | Prueba de vida | 200 |
| GET | `/contactos?q=texto` | Sin `q`: todos. Con `q`: coincidencia aproximada | 200 |
| GET | `/contactos/{id}` | Un contacto | 200 / 404 |
| POST | `/contactos` | Crear | 201 / 400 (validación) / 409 (teléfono repetido) |
| PUT | `/contactos/{id}` | Actualizar | 200 / 400 / 404 / 409 |
| POST | `/contactos/eliminar` | Eliminar varios: `{"ids":[1,2]}` | 200 / 400 |
| DELETE | `/contactos/{id}` | Eliminar uno | 200 / 404 |

Errores: `{"mensaje": "..."}`. Validaciones (repetidas en el servidor): teléfono 9 dígitos y único,
nombre y apellido obligatorios (máx. 200), correo `xxx@yyyy.uuuu`.

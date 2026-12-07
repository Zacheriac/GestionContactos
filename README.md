# Gestión de Contactos (Android, Kotlin)

Laboratorio de Desarrollo de Sistemas Móviles — UNMSM, EP Ingeniería de Sistemas.

**Estudiante:** Ana Cristina Rojas Suarez

Sistema móvil para registrar, consultar, actualizar y eliminar contactos.
Tecnologías: Kotlin, Jetpack Compose, Material 3, ViewModel + Flow, **cliente Ktor** (REST).

**Versión 2 (REST API):** la persistencia ya no usa Room. La app es cliente del servidor Ktor de la
carpeta [`servidor/`](servidor/README.md) (SQLite en el servidor). La dirección del servidor se cambia
desde el engranaje de la barra superior de la app (con botón *Probar*).

## Arquitectura

```
App Android (Compose + ViewModel + Ktor Client)  --HTTP/JSON-->  Servidor Ktor (Routing → Servicio → Repositorio) → SQLite
```

La app no guarda contactos en el celular: cada pantalla los pide al servidor.

## Capturas
| App | Bienvenida | Listar y buscar |
|---|---|---|
| ![App](capturas/00-app.jpg) | ![Bienvenida](capturas/01-bienvenida.jpg) | ![Listar](capturas/02-listar.jpg) |

| Crear | Validación | Actualizar |
|---|---|---|
 | ![Crear](capturas/03-crear.jpg) | ![Validación](capturas/04-validacion.jpg) | ![Actualizar](capturas/05-actualizar.jpg) |

| Eliminar | Configurar servidor | Primer contacto |
|---|---|---|
| ![Eliminar](capturas/06-eliminar.jpg) | ![Servidor](capturas/07-servidor.jpg) |![Primer](capturas/08-pcontacto.jpg) |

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

## Procedimientos asíncronos

- Las llamadas de red son funciones `suspend` (Ktor Client) lanzadas en `viewModelScope`, por lo que
  no bloquean el hilo de la interfaz.
- El estado se expone con `StateFlow` (`contactos`, `cargando`, `busqueda`) y la UI se actualiza al
  recibir los datos; mientras tanto se muestra el indicador de carga.
- La búsqueda usa `debounce(300)` y `collectLatest`: espera 300 ms tras escribir y cancela la consulta
  anterior si el usuario sigue escribiendo.
- Se definieron *timeouts* (conexión 8 s, petición 10 s) y los errores de red se informan con un
  mensaje sin cerrar la app. `CancellationException` se relanza para respetar la cancelación.
- El servidor Ktor (Netty) también atiende las peticiones con corrutinas.

## Seguridad en la aplicación móvil

| Medida aplicada | Detalle |
|---|---|
| Validación en cliente y servidor | Las reglas se repiten en el servidor (nunca confiar solo en el cliente); respuestas 400 y 409. |
| Consultas parametrizadas | El acceso a SQLite usa Exposed, sin concatenar SQL (previene inyección SQL). |
| Mínimo privilegio | La app solo declara el permiso `INTERNET`. |
| Tráfico cifrado en release | HTTP (`usesCleartextTraffic`) solo está habilitado en el build *debug* (emulador/pruebas); el release usa solo HTTPS. |
| Manejo de errores | Mensajes claros al usuario, sin exponer detalles internos del servidor. |
| Copias de seguridad | `allowBackup` desactivado para que los datos de la app no salgan en backups. |

**Limitaciones y mejoras futuras:** la API no tiene autenticación (agregar API key o JWT); la base
SQLite del servidor no está cifrada (usar SQLCipher); el build release no tiene ofuscación R8 activada;
falta límite de peticiones en el servidor; en producción el servidor debería exponerse solo por HTTPS.

## Cómo probarlo

### Opción A: emulador de Android Studio (recomendada)

1. Abrir la carpeta del proyecto en Android Studio.
2. En una terminal: `cd servidor && ./gradlew run` (requiere **JDK 21**). Queda escuchando en el puerto 8080.
3. Ejecutar la app en el emulador. La dirección por defecto es `http://10.0.2.2:8080`
   (el `localhost` de la PC visto desde el emulador), no hay que cambiar nada.
4. Crear un contacto de prueba. La base de datos empieza vacía.

### Opción B: celular físico con el APK

1. Instalar el APK de la sección **Releases** del repositorio.
2. Levantar el servidor en una PC (paso 2 de la opción A). El celular y la PC deben estar en la misma red wifi.
3. En la app: engranaje → escribir `http://IP-DE-LA-PC:8080` → **Probar** → **Guardar**.

### Opción C: servidor en GitHub Codespaces

1. En GitHub: **Code → Codespaces → Create codespace on main**. En su terminal: `cd servidor && ./gradlew run`
2. Pestaña **Ports**: puerto 8080 → clic derecho → *Port Visibility* → **Public**. Copiar la dirección
   (`https://…-8080.app.github.dev`).
3. En la app: engranaje → pegar la dirección → **Probar** → **Guardar**.

> El Codespace se detiene tras un tiempo sin actividad; al reiniciarlo hay que volver a ejecutar el servidor.

## Compilar sin Android Studio

Cada `push` a GitHub ejecuta el workflow (pestaña *Actions*): corre las pruebas, genera el APK
(`GestionContactos-debug-apk`) y compila el servidor (`servidor-contactos-jar`), probándolo con
llamadas reales a la API. Ese APK se instala en cualquier celular Android.

Local (si se tiene JDK y Android SDK): `./gradlew assembleDebug`

## Proyecciones futuras
Con el objetivo de llevar la aplicación de un entorno de pruebas local a una solución funcional de uso real —similar al comportamiento nativo de sincronización en Android—, se plantean las siguientes mejoras a futuro:

Despliegue continuo en la nube (24/7): Migrar el servidor Ktor y la base de datos desde la ejecución local hacia un servicio en la nube (como Render, Railway o AWS). Esto elimina la dependencia de tener una PC o Codespace encendido y garantiza disponibilidad permanente desde cualquier red.

Autenticación y respaldo asociado a cuenta (recuperación ante pérdida o robo): Implementar un sistema de registro e inicio de sesión (mediante correo electrónico y tokens JWT o Firebase Auth) para vincular cada agenda de contactos a un usuario específico. De este modo, si el usuario pierde o le roban el dispositivo, solo deberá instalar la aplicación en un nuevo teléfono e iniciar sesión con su correo para recuperar automáticamente todos sus contactos almacenados en el servidor.

Sincronización híbrida (Offline-First): Reincorporar una base de datos local (Room) como caché en el dispositivo que se sincronice en segundo plano con la API REST en la nube, permitiendo consultar o registrar contactos sin conexión a internet y actualizarlos en el servidor apenas se recupere la red.

Seguridad en producción: Habilitar cifrado obligatorio mediante HTTPS, aplicar rate limiting en los endpoints, cifrar la base de datos en el servidor (SQLCipher o PostgreSQL administrado) y activar la ofuscación con R8 en el APK de distribución.

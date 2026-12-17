# GameRadar

Catálogo de juegos gratuitos para PC y navegador con filtros de género. Datos y carátulas de [FreeToGame.com](https://www.freetogame.com/).

[Abrir repositorio](https://github.com/Md0609/GameRadar) · [API](https://www.freetogame.com/api/games)

## Ejecución

Abrir la carpeta raíz en Android Studio con SDK 37.2 y JDK integrado de Android Studio. Ejecutar el módulo app en Android 8.0 o posterior. Para compilar y probar desde terminal, usar `./gradlew assembleDebug testDebugUnitTest`.

La pantalla usa Compose y Coil. Retrofit y kotlinx.serialization leen el catálogo en data. El repositorio transforma cada DTO en un Juego de domain. El ViewModel expone estados de carga, error y éxito. Reintentar conserva el género seleccionado.

## Pruebas y auditoría

La consulta completa devolvió 419 juegos y el filtro shooter devolvió 122. La categoría zzz dio HTTP 404 con el mensaje «No category found, please check the correct parameters.». La ruta gamez devolvió HTML con HTTP 200, por lo que para probar HttpException sirve mejor zzz.

Capturas de la app en el emulador con el estado obtenido de WorkManager. Se usó una espera temporal de ocho segundos, retirada de la versión final.

| Catálogo | ENQUEUED | RUNNING | SUCCEEDED |
| --- | --- | --- | --- |
| ![Catálogo](docs/catalogo.png) | ![En cola](docs/cola.png) | ![En ejecución](docs/ejecucion.png) | ![Finalizado](docs/resultado.png) |

Con la wifi apagada el trabajo quedó en cola. Al encenderla pasó a ejecución y Logcat registró «Sincronizados 419 juegos» bajo GameRadarSync. Al desconectar el cargador también quedó en cola y al reconectarlo terminó automáticamente. KEEP evita peticiones duplicadas mientras hay una pendiente. La sincronización descarga y cuenta los juegos, sin almacenarlos.

### Background Task Inspector

Las tres capturas de Android Studio muestran la misma solicitud de `SincronizacionWorker`, con UUID `7d861186-80fb-4c87-9ce2-03ad07955359`. Para poder observar la ejecución, la compilación de auditoría incorporó una espera de 30 segundos. El código de la entrega no incluye esa espera.

**1. ENQUEUED** · Con el cargador conectado y la wifi apagada, el trabajo espera una red no medida. En Task Details se ven ambas restricciones.

![Trabajo en cola y restricciones](docs/inspector-enqueued.jpg)

**2. RUNNING** · Al activar la wifi, el sistema inició el trabajo sin volver a pulsar el botón.

![Sincronización en ejecución](docs/inspector-running.jpg)

**3. SUCCEEDED** · La descarga terminó sin reintentos. Logcat registró `GameRadarSync: Sincronizados 419 juegos`.

![Sincronización completada](docs/inspector-succeeded.jpg)

## Preguntas de comprensión

### 1. ¿Qué ocurre sin el permiso INTERNET?

En el emulador la app se cerró. Logcat mostró `FATAL EXCEPTION: OkHttp Dispatcher` y `java.lang.SecurityException: Permission denied (missing INTERNET permission?)`. Es un error de configuración del manifiesto. El usuario no puede solucionarlo cambiando de red o reintentando. Capturarlo en el ViewModel ocultaría el defecto y, en este caso, la excepción se lanzó en un hilo de OkHttp. Se restauró el permiso en la versión final.

### 2. ¿Qué cambia si short_description pasa a llamarse summary?

Solo cambia la anotación a `@SerialName("summary")` en JuegoDto.kt. La propiedad Kotlin sigue siendo shortDescription y el mapper continúa asignándola a Juego.resumen. La pantalla consume Juego. La prueba campoRenombrado reproduce MissingFieldException con el contrato anterior. El ViewModel captura SerializationException y muestra un error de formato.

### 3. ¿Por qué queda en ENQUEUED?

WorkManager conserva la solicitud y el sistema decide cuándo ejecutarla según las restricciones y los recursos disponibles. Deben cumplirse simultáneamente la carga y UNMETERED. Esta última exige una red no medida, normalmente wifi. Otra red no medida también puede cumplirla y una wifi marcada como medida puede quedar excluida.

### 4. ¿Por qué retry y failure?

Una IOException puede deberse a un corte temporal. Con retry, WorkManager reprograma el trabajo con una espera. Un error HTTP como 404 suele requerir corregir la petición. La práctica usa failure para todos los errores HTTP. En producción convendría distinguir respuestas transitorias como 429 o 503.

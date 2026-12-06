# PagoFlex

Aplicación Android para revisar y pagar compromisos de pago (cuotas, arriendos, mensualidades, créditos) que distintas organizaciones cobran a sus clientes. Proyecto de la asignatura DSY1105 Desarrollo de Aplicaciones Móviles, Duoc UC.

- App (este repositorio): https://github.com/Daniloko12/PagoFlex
- Microservicios: https://github.com/Daniloko12/PagoFlex-microservicios

## Integrantes

| Integrante | Usuario GitHub |
|---|---|
| Felipe Veliz | velizntd |
| Danilo Poblete | Daniloko12 |

## Tecnologías

- Kotlin 2.2, Jetpack Compose con Material 3 y arquitectura MVVM (ViewModel + StateFlow).
- Retrofit 2 + Gson para consumir los microservicios (por el API Gateway) y la API pública mindicador.cl.
- ML Kit (reconocimiento de texto) para leer boletas con la cámara.
- WorkManager y notificaciones para los recordatorios de pago.
- Pruebas unitarias con JUnit 4 y kotlinx-coroutines-test; cobertura con JaCoCo.

## Roles

| Rol | Qué puede hacer | Usuario de prueba |
|---|---|---|
| Usuario (cliente) | Ver sus compromisos y su avance, pagar con tarjeta guardada o nueva, reportar un cobro, recomendar organizaciones, editar su perfil | crojas@correo.ejemplo |
| Administrador | Panel con gráficos, registrar, editar y anular compromisos de cualquier empresa, gestionar clientes, reportes, recomendaciones y movimientos | alagos@pagoflex.ejemplo |
| Empresa | Registrar y editar los compromisos de su propia organización y revisar su cobranza | pmorales@loshalcones.ejemplo |
| Soporte | Tomar y resolver reportes de clientes y avanzar recomendaciones | cnunez@pagoflex.ejemplo |

Todas las cuentas de prueba usan la contraseña `Pago#2026`. Un cliente no puede agregar compromisos: los registra la empresa que cobra o un administrador.

## Funcionalidades

- Inicio de sesión único que reconoce el rol, creación de cuenta y recuperación de contraseña con un código de 6 dígitos.
- Compromisos con filtros, detalle y avance de cuotas (por ejemplo 10 de 12). Cada monto indica si es el valor de una cuota o el total.
- Fechas elegidas con DatePicker.
- Pago con débito, crédito o pago simulado; generación automática de la siguiente cuota y comprobante.
- Foto de perfil desde cámara o galería y foto de la boleta al registrar un compromiso. Las imágenes se guardan en el servidor y la base de datos solo guarda su URL.
- Lectura automática del monto, la fecha y la empresa desde la foto de la boleta.
- Escaneo de tarjetas con la cámara: completa el número, el vencimiento y el titular. La lectura se hace en el teléfono y la foto se borra al terminar.
- Ajustes: 5 temas de color (Esmeralda, Océano, Lavanda, Grafito y Frambuesa), apariencia clara, oscura o según el teléfono, letra normal o grande y restablecer ajustes.
- Indicadores económicos (UF, dólar y UTM) desde la API pública mindicador.cl, con su variación respecto del valor anterior: ▲ en verde si sube y ▼ en rojo si baja.
- Recordatorios de vencimiento con notificaciones y modo sin conexión.
- Persistencia local con SharedPreferences: sesión, servidor elegido, tema, apariencia, tamaño de letra y última sincronización.
- Animaciones en mensajes, tarjetas y cambios de estado.

## Recursos nativos

- Cámara (foto de perfil, de boletas y escaneo de tarjetas).
- Galería de imágenes.
- Notificaciones locales programadas con WorkManager.

## Endpoints que consume la app

Todas las rutas pasan por el API Gateway (`http://<IP del PC>:8080`).

| Método | Ruta | Microservicio |
|---|---|---|
| POST | /api/usuarios/login | ms-usuarios |
| GET, POST | /api/usuarios | ms-usuarios |
| PUT | /api/usuarios/{id}, /api/usuarios/{id}/avatar, /api/usuarios/{id}/clave | ms-usuarios |
| POST | /api/recuperacion/codigos, /api/recuperacion/verificar, /api/recuperacion/clave | ms-usuarios |
| GET | /api/comunas, /api/reconocimientos, /api/reconocimientos/obtenidos | ms-usuarios |
| GET | /api/archivos/avatares/{nombre} | ms-usuarios |
| GET, POST, PUT | /api/compromisos | ms-compromisos |
| GET | /api/compromisos/{id}/boleta | ms-compromisos |
| GET | /api/archivos/boletas/{nombre} | ms-compromisos |
| GET, POST | /api/anulaciones | ms-compromisos |
| GET | /api/empresas, /api/rubros | ms-compromisos |
| GET, POST | /api/reportes · PUT /api/reportes/{id} | ms-compromisos |
| GET, POST | /api/recomendaciones · PUT /api/recomendaciones/{id}/estado | ms-compromisos |
| GET | /api/recomendaciones/contactos, /api/recomendaciones/historial | ms-compromisos |
| GET, POST | /api/pagos | ms-pagos |
| GET, POST | /api/tarjetas · DELETE /api/tarjetas/{id} | ms-pagos |
| GET | /api/movimientos | ms-movimientos |
| POST | /api/admin/{usuarios, compromisos, pagos, movimientos}/restablecer | los cuatro |

API externa: `GET https://mindicador.cl/api` para los valores del día y `GET https://mindicador.cl/api/{uf|dolar|utm}` para el valor anterior con que se calcula la variación.

## Cómo ejecutar

1. Levantar los microservicios siguiendo el README de https://github.com/Daniloko12/PagoFlex-microservicios (MySQL, Eureka, los cuatro servicios y el Gateway en el puerto 8080).
2. Abrir esta carpeta en Android Studio y esperar la sincronización de Gradle.
3. Ejecutar la app en un emulador o en un teléfono.
   - En el emulador la app usa `http://10.0.2.2:8080` y no hay que configurar nada.
   - En un teléfono, el teléfono y el PC deben estar en la misma red. En la pantalla de ingreso, menú ⋮ → Servidor, escribir la IP del PC (por ejemplo `192.168.1.20`).

## Pruebas unitarias

Las pruebas están en `app/src/test/java/com/example/pagoflex`, ordenadas igual que el código:

| Carpeta | Qué prueba |
|---|---|
| `viewmodel/` | Los ViewModel: formularios (cuenta, compromiso, pago), indicadores y `PagoFlexViewModel` separado en sesión, pagos y gestión por rol |
| `model/` | Reglas de negocio, permisos por rol, consultas de la base de datos, lector de boletas, correos, códigos de recuperación |
| `data/` | Repositorio, sesión guardada y traducción de la respuesta de mindicador.cl |
| `soporte/` | Herramientas de prueba: `ServidorFalso` (reemplaza a los microservicios), `Escenario` (arma la app con datos de prueba), `PreferenciasEnMemoria` y `ReglaCorrutinas` |

Cada prueba revisa una sola conducta y sigue el orden preparar → ejecutar → comprobar. El nombre dice qué se hace, en qué situación y qué se espera, por ejemplo `pagar_conTarjetaDeOtroMedioDePago_noSePaga`.

Ejecutar las pruebas y el reporte de cobertura (desde la carpeta del proyecto):

```bash
./gradlew testDebugUnitTest
./gradlew reporteCoberturaLogica
./gradlew verificarCoberturaLogica
```

En Windows se usa `gradlew.bat` en lugar de `./gradlew`. El reporte queda en `app/build/reports/jacoco/reporteCoberturaLogica/html/index.html` y mide los paquetes `model`, `viewmodel` y `data` (la lógica de la app). `verificarCoberturaLogica` falla si la cobertura de líneas baja del 80 %.

En Android Studio también se puede hacer clic derecho en la carpeta `test` → Run 'Tests in pagoflex' with Coverage.

## APK firmado y llave

| Archivo | Ubicación |
|---|---|
| Llave de firma | `firma/pagoflex.jks` (alias `pagoflex`) |
| Datos de la llave | `firma/firma.properties` |
| Configuración de firma | `app/build.gradle.kts`, bloque `signingConfigs` y `buildTypes.release` |
| APK firmado | `apk/PagoFlex.apk` |

La llave es solo para este proyecto académico y no se usa en ninguna tienda. Para volver a generar el APK firmado:

```bash
./gradlew assembleRelease
```

El APK queda en `app/build/outputs/apk/release/app-release.apk`. También se puede generar desde Android Studio con Build → Generate Signed App Bundle or APK → APK, eligiendo `firma/pagoflex.jks`.

## Trabajo colaborativo

| Integrante | Usuario GitHub | Commits en main |
|---|---|---|
| Felipe Veliz | velizntd | 47 |
| Danilo Poblete | Daniloko12 | 52 |

Cada funcionalidad se trabajó en una rama propia y entró a `develop` y `main` mediante pull requests. El detalle por persona está en [Contributors](https://github.com/Daniloko12/PagoFlex/graphs/contributors) y en el [historial de commits](https://github.com/Daniloko12/PagoFlex/commits/main). Para contarlos: `git log --no-merges --format=%ae main | sort | uniq -c`.

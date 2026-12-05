# AlquilaUDB — Matriz de pruebas y evidencias de la Fase IV

**Proyecto:** AlquilaUDB · DWF901
**Fecha de corte:** 5 de diciembre de 2026
**Rama:** `fase-iv-spring`
**Último commit confirmado:** `8158325` — Conservar identificador tras rechazo CSRF en JSF
**Entorno probado:** Windows 11, Java 11, Tomcat 9.0.121, MySQL/XAMPP, NetBeans, Firefox, Maven, JUnit 5.

## 1. Alcance y criterio de lectura

Esta matriz separa resultados **observados** de tareas **pendientes**. Una respuesta HTTP concreta demuestra únicamente el comportamiento de la solicitud probada; no equivale a una auditoría de seguridad ni a cobertura integral de la aplicación. Las pruebas de autenticación HTTP Basic se realizaron en `localhost`; no constituyen validación para exposición pública sin HTTPS.

Estados: **APROBADA** (resultado observado), **PENDIENTE** (falta prueba), **LIMITACIÓN** (riesgo o alcance conocido).

## 2. Pruebas automatizadas

| ID | Caso | Resultado observado | Estado |
|---|---|---|---|
| AUT-01 | Reglas de precio y habitaciones (`ReglasViviendaServiceTest`) | 13 pruebas exitosas | APROBADA |
| AUT-02 | Filtro REST y permisos (`SeguridadApiFilterTest`) | 20 pruebas exitosas | APROBADA |
| AUT-03 | Autenticación repetida y perfiles (`AutenticacionSpringServiceTest`) | 6 pruebas exitosas | APROBADA |
| AUT-04 | Total de JUnit en NetBeans | `Tests run: 39, Failures: 0, Errors: 0, Skipped: 0` | APROBADA |
| AUT-05 | Repetición de JUnit tras la corrección final en `ViviendaJpaBean` (commit `8158325`) | `Tests run: 39, Failures: 0, Errors: 0, Skipped: 0` el 05-12-2026 a las 17:47 (-06:00) | APROBADA |
| AUT-06 | Compilación y empaquetado Maven del proyecto | `BUILD SUCCESS`; `maven-war-plugin:3.4.0` generó `target/AlquilaUDB-1.0-SNAPSHOT.war` | APROBADA |

## 3. API REST y seguridad

| ID | Solicitud o escenario | Resultado observado | Estado |
|---|---|---|---|
| API-01 | GET `/api/estado` anónimo | HTTP 200, JSON de API activa | APROBADA |
| API-02 | GET `/api/viviendas` anónimo | HTTP 200, listado JSON de viviendas | APROBADA |
| API-03 | GET `/api/viviendas/1` anónimo | HTTP 200, detalle | APROBADA |
| API-04 | GET `/api/viviendas/1/resenas` anónimo | HTTP 200, seis reseñas | APROBADA |
| API-05 | POST público de reseña `/api/viviendas/26/resenas` | HTTP 201, reseña ID 12 | APROBADA |
| API-06 | GET posterior de reseñas de vivienda 26 | HTTP 200, ID 12 persistido con fecha | APROBADA |
| API-07 | POST `/api/viviendas` sin credenciales | HTTP 401 | APROBADA |
| API-08 | POST `/api/viviendas` como VISITANTE con contraseña correcta | HTTP 403 | APROBADA |
| API-09 | POST `/api/viviendas` como ADMIN con JSON `{}` | HTTP 400 por validación, después de autenticar | APROBADA |
| API-10 | Contraseña incorrecta | HTTP 401 | APROBADA |
| API-11 | Antigua `X-API-Key` sin usuario | HTTP 401: no concede acceso administrativo | APROBADA |
| API-12 | ADMIN autenticándose repetidamente tras corregir `UserDetails` reutilizado | Tres POST REST seguidos: HTTP 400, 400, 400 | APROBADA |
| API-13 | Crear vivienda desechable ID 27 para eliminación JSF | HTTP 201 | APROBADA |
| API-14 | Consultar ID 27 tras eliminación JSF | HTTP 404 | APROBADA |

**Incidencia corregida:** Spring Security registraba `BCryptPasswordEncoder.matches Empty encoded password` al reutilizar `UserDetails` cuya contraseña había sido borrada después de autenticar. Se cambió el servicio para evitar reutilizar esos objetos; luego se observaron tres autenticaciones consecutivas correctas y seis nuevas pruebas JUnit satisfactorias.

## 4. JSP / JDBC / Servlet

| ID | Caso | Resultado observado | Estado |
|---|---|---|---|
| JSP-01 | Listado público `/vivienda` | HTTP 200 y diez viviendas visibles | APROBADA |
| JSP-02 | GET edición sin autenticación | HTTP 401 | APROBADA |
| JSP-03 | POST administrativo anónimo | HTTP 401 | APROBADA |
| JSP-04 | VISITANTE intenta abrir edición | HTTP 403 | APROBADA |
| JSP-05 | ADMIN abre edición de ID 26 | HTTP 200 | APROBADA |
| JSP-06 | GET `accion=eliminar&id=26` como ADMIN | HTTP 405; no se elimina | APROBADA |
| JSP-07 | POST ADMIN sin token CSRF | HTTP 403 | APROBADA |
| JSP-08 | Guardar sin cambiar datos con ADMIN y token CSRF legítimo | Mensaje «La vivienda fue actualizada correctamente»; regreso al listado | APROBADA |
| JSP-09 | Verificación posterior de vivienda 26 | HTTP 200, vivienda conservada | APROBADA |

La eliminación JSP fue trasladada de enlace GET a formulario POST, con control de token CSRF de sesión. Se comprobó que GET no elimina registros y que POST sin token se rechaza. No se documenta aún una eliminación JSP positiva sobre registro desechable.

## 5. JSF / CDI / JPA / Hibernate

| ID | Caso | Resultado observado | Estado |
|---|---|---|---|
| JSF-01 | Listado `/viviendas-jpa.xhtml` anónimo | HTTP 200, diez viviendas en Firefox | APROBADA |
| JSF-02 | Formulario de edición sin credenciales | HTTP 401 después de instalar filtro | APROBADA |
| JSF-03 | Formulario de edición con VISITANTE | HTTP 403 | APROBADA |
| JSF-04 | Formulario de edición con ADMIN | HTTP 200 | APROBADA |
| JSF-05 | Guardar formulario de edición sin alterar campos | Vuelve al listado sin error; ID 26 luego HTTP 200 | APROBADA para navegación; no prueba cambio efectivo |
| JSF-06 | Acceder a confirmación de eliminación sin credenciales | HTTP 401 | APROBADA |
| JSF-07 | Acceder a confirmación como VISITANTE | HTTP 403 | APROBADA |
| JSF-08 | Acceder a confirmación como ADMIN | HTTP 200; pantalla visible | APROBADA |
| JSF-09 | Confirmar eliminación legítima de ID 27 como ADMIN | Regreso al listado y GET ID 27 -> HTTP 404 | APROBADA |
| JSF-10 | Manipular `csrfToken` en confirmación de ID 29 | Mensaje «Solicitud rechazada: falta un token CSRF válido» | APROBADA |
| JSF-11 | Comprobar persistencia de ID 29 tras intento con token inválido | GET ID 29 -> HTTP 200 | APROBADA |
| JSF-12 | Corregir visualización del ID tras rechazo CSRF | La vista conserva «Vas a eliminar la vivienda ID 29» | APROBADA |
| JSF-13 | Eliminar ID 29 con formulario legítimo | GET ID 29 -> HTTP 404 | APROBADA |
| JSF-14 | Comprobar que ID 26 sigue intacta | GET ID 26 -> HTTP 200, precio 275, dos habitaciones | APROBADA |
| JSF-15 | Verificar en la práctica los filtros JSF (buscar, tipo, disponibles, AJAX) tras los últimos cambios | Listado renderizado; no se documentan todos los filtros accionados después de la revisión final | PENDIENTE |

La confirmación de eliminación fue separada del formulario público de búsquedas. El intento con token inválido se rechazó y la vivienda temporal permaneció; posteriormente se eliminó mediante el formulario legítimo. La vista conservó el identificador tras la corrección publicada en `8158325`.

## 6. Integración Spring y cliente HTML

| ID | Caso | Resultado observado | Estado |
|---|---|---|---|
| SPR-01 | Endpoint Spring `/spring/estado` | Servicio Spring activo y reglas de ejemplo correctas | APROBADA |
| SPR-02 | Crear y editar vivienda vía REST con validación Spring | Registro y actualización observados; validación y persistencia en logs | APROBADA |
| CLI-01 | Cliente REST en Firefox | Diez tarjetas de viviendas visibles | APROBADA |
| CLI-02 | ADMIN modifica vivienda mediante cliente REST | Mensaje «Vivienda actualizada (ID 1)» | APROBADA |
| CLI-03 | VISITANTE intenta modificar desde cliente REST | Mensaje de falta de permisos ADMIN | APROBADA |
| CLI-04 | Contraseña incorrecta desde cliente REST | Mensaje de credenciales incorrectas | APROBADA |

## 7. Seguridad, limitaciones y acciones antes de liberación

- **LIMITACIÓN:** la configuración utiliza HTTP Basic para un entorno de demostración local. Para publicación externa se requiere HTTPS, configuración segura de secretos y revisión de la autenticación y de la protección CSRF de todos los flujos aplicables.
- **LIMITACIÓN:** se usa Spring Security Core integrado mediante servicios y filtros propios; no se afirma que exista una cadena completa de Spring Security para toda la aplicación.
- **LIMITACIÓN:** la cobertura de 39 pruebas JUnit no equivale al 100 % de cobertura de código; faltan métricas de cobertura y pruebas automatizadas de integración/despliegue.
- **PENDIENTE:** revisar `README.md` para eliminar instrucciones obsoletas de `X-API-Key`, detallar variables de entorno, instalación, perfiles, ejecución y limitaciones para producción.
- **PENDIENTE:** comprobar filtros de búsqueda JSF después del último cambio; revisar el flujo de eliminación JSP positiva con registro desechable si se exige cobertura completa.
- **PENDIENTE:** actualizar el indicador `fase: III` del endpoint `/api/estado` si la entrega final debe indicar Fase IV, y volver a probar.
- **PENDIENTE:** verificar despliegue reproducible del WAR en entorno limpio con base de datos y dependencias documentadas.
- **PENDIENTE:** una vez verificada la documentación y la entrega, decidir cierre de la rama de desarrollo o integración en `main`.

## 8. Registro de cambios relevantes

- `d11515b` — Corregir autenticación y proteger operaciones JSP y JSF.
- `69cf81a` — Proteger eliminación JSF con confirmación y CSRF.
- `8158325` — Conservar identificador tras rechazo CSRF en JSF.

**Estado del documento:** matriz actualizada con la ejecución final de 39 pruebas JUnit y el WAR generado el 5 de diciembre de 2026. Los controles pendientes identificados siguen sin darse por aprobados.

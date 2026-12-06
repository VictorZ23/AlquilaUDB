# AlquilaUDB — Fase IV: Spring, seguridad y pruebas

**Proyecto:** AlquilaUDB · DWF901
**Fecha de evidencia:** 5 de diciembre de 2026
**Rama de trabajo:** `fase-iv-spring`
**Estado actualizado al 5 de diciembre de 2026:** integración Spring y roles comprobada en local; posteriormente se ejecutaron 39/39 pruebas JUnit y se generó WAR con `BUILD SUCCESS`, según matriz de pruebas. Despliegue externo/producción no comprobado. Las modificaciones recientes de filtros REST aún requieren repetir la batería y confirmar publicación.

## 1. Objetivo y alcance

La Fase IV incorpora componentes de Spring a la aplicación Java EE existente y protege las operaciones administrativas de la API REST por autenticación y roles, sin impedir las consultas públicas ni la publicación de reseñas. Conserva la arquitectura JSP/JSF + CDI + JPA/Hibernate + Jersey + MySQL de las fases anteriores.

Esta es una implementación **académica para entorno local**. No constituye una configuración de seguridad lista para Internet.

## 2. Tecnologías y arquitectura

- **Java 11**, **Maven** y **Apache Tomcat 9** (API `javax.*`).
- **Spring Context 5.3.39** para IoC e inyección del servicio de reglas de negocio.
- **Spring Security Core 5.8.16** para comprobar credenciales y asignar autoridades.
- **Jersey 2.48** para los recursos REST y el filtro `ContainerRequestFilter`.
- **JPA/Hibernate 5.6.15.Final** y **MySQL** para persistencia.
- Cliente REST HTML y JavaScript, probado en Mozilla Firefox.

> **Nota arquitectónica:** se utiliza Spring Security Core desde un servicio invocado por un filtro de Jersey; **no** se ha configurado la cadena completa de filtros web de Spring Security. La autorización por rol se aplica en `SeguridadApiFilter.java`.

### Componentes de la Fase IV

| Componente | Responsabilidad |
|---|---|
| `SpringConfig` | Registra el escaneo de componentes Spring. |
| `SpringInicioListener` | Inicia y cierra el contexto de Spring. |
| `ReglasViviendaService` | Valida precio positivo y finito, y número positivo de habitaciones. |
| `ViviendaResource` | Usa el servicio de Spring en operaciones de registro y actualización. |
| `AutenticacionSpringService` | Lee contraseñas del entorno, verifica credenciales mediante BCrypt y asigna roles. |
| `SeguridadApiFilter` | Mantiene operaciones públicas y exige `ROLE_ADMIN` para administrar viviendas. |
| `cliente-rest.html` | Envía HTTP Basic en las operaciones administrativas y presenta mensajes de error. |

## 3. Requisitos y configuración local

1. Tener disponibles Java 11, Maven, Tomcat 9, MySQL y una copia de la base `alquilaudb` con la configuración de persistencia correspondiente al entorno.
2. Abrir el proyecto Maven WAR en NetBeans.
3. Configurar estas variables de entorno del sistema o del usuario de Windows **antes de arrancar NetBeans y Tomcat**:

   | Variable | Uso | Condición |
   |---|---|---|
   | `ALQUILAUDB_ADMIN_PASSWORD` | Contraseña del usuario `admin`. | Obligatoria para autenticar; mínimo 12 caracteres. |
   | `ALQUILAUDB_VISITANTE_PASSWORD` | Contraseña del usuario `visitante`. | Necesaria para probar el rol VISITANTE; mínimo 12 caracteres. |

   Para configurarlas sin escribir contraseñas en el historial de la terminal: abrir **Configuración avanzada del sistema → Variables de entorno**, agregar o editar las dos variables y reiniciar NetBeans completamente. No registrar sus valores en Git, capturas ni documentación.

4. Detener Tomcat antes de ejecutar **Clean and Build**. Verificar `BUILD SUCCESS`, iniciar la aplicación y acceder a `http://localhost:8080/AlquilaUDB/cliente-rest.html`.
5. Los usuarios de prueba son `admin` (`ROLE_ADMIN`) y `visitante` (`ROLE_VISITANTE`). No hay registro público de cuentas en esta implementación.

### Cambio respecto a la Fase III

`ALQUILAUDB_API_KEY` y la cabecera `X-API-Key` **ya no autorizan** operaciones administrativas. El filtro requiere una cabecera HTTP Basic válida y el rol `ROLE_ADMIN`. Retirar las instrucciones antiguas de API Key del README principal cuando se actualice.

## 4. Reglas de acceso de la API

**URL base local:** `http://localhost:8080/AlquilaUDB/api`

| Operación | Ruta | Acceso |
|---|---|---|
| Consultar el estado | `GET /estado` | Público. |
| Listar viviendas | `GET /viviendas` | Público. |
| Consultar vivienda | `GET /viviendas/{id}` | Público. |
| Consultar reseñas | `GET /viviendas/{id}/resenas` | Público. |
| Publicar reseña | `POST /viviendas/{id}/resenas` | Público, sujeto a validaciones de datos. |
| Registrar vivienda | `POST /viviendas` | `ROLE_ADMIN`. |
| Modificar vivienda | `PUT /viviendas/{id}` | `ROLE_ADMIN`. |
| Eliminar vivienda | `DELETE /viviendas/{id}` | `ROLE_ADMIN`. |

El filtro permite además métodos `HEAD` y `OPTIONS` sin autenticar. El comportamiento de cada recurso depende de los métodos implementados en Jersey.

### Respuestas principales

| HTTP | Interpretación en estas pruebas |
|---|---|
| `200 OK` | Consulta pública satisfactoria. |
| `400 Bad Request` | Usuario administrador autorizado, pero datos JSON inválidos (p. ej., falta `titulo`). |
| `401 Unauthorized` | Faltan credenciales, son incorrectas o se intenta utilizar solo `X-API-Key`. |
| `403 Forbidden` | Usuario `visitante` correctamente autenticado sin permiso para administrar. |
| `503 Service Unavailable` | Contexto/servicio de autenticación no disponible o configuración administrativa ausente. |

## 5. Evidencias de pruebas manuales

Las siguientes pruebas se realizaron localmente el **5 de diciembre de 2026**. Los estados indicados son **observados** en Git Bash y/o Mozilla Firefox, no una suposición.

| ID | Escenario | Resultado observado | Estado |
|---|---|---|---|
| SEG-01 | POST de vivienda sin credenciales | HTTP 401; requiere autenticación administrativa. | Superada. |
| SEG-02 | POST con `admin` y contraseña correcta, cuerpo `{}` | HTTP 400; falta el título. Confirma acceso al validador. | Superada. |
| SEG-03 | POST con `visitante` y contraseña correcta | HTTP 403; perfil sin permiso administrativo. | Superada. |
| SEG-04 | POST con contraseña incorrecta | HTTP 401; credenciales rechazadas. | Superada. |
| SEG-05 | POST con la antigua `X-API-Key` y sin HTTP Basic | HTTP 401; clave heredada no concede acceso. | Superada. |
| SEG-06 | GET `/api/estado` sin autenticación tras retirar API Key | HTTP 200; JSON informa que la API REST está activa. | Superada. |
| SEG-07 | GET `/api/viviendas` sin autenticación tras retirar API Key | HTTP 200; listado JSON de 10 viviendas de la base de pruebas. | Superada. |
| SEG-08 | Editar vivienda con ADMIN en Firefox | Mensaje de actualización satisfactoria (ID 1). | Superada. |
| SEG-09 | Editar vivienda con VISITANTE en Firefox | Mensaje de falta de permisos de ADMIN. | Superada. |
| SPR-01 | Servicio `/spring/estado` | Spring activo; reglas de vivienda válida/inválida comprobadas. | Superada anteriormente. |
| SPR-02 | Registrar y actualizar vivienda desde API REST | Se observaron validaciones de Spring antes de INSERT/UPDATE de Hibernate. | Superada anteriormente. |

**Actualización posterior:** se ejecutaron 39 pruebas JUnit aprobadas y se documentaron verificaciones manuales adicionales de JSP, JSF, reseñas y CSRF en `docs/matriz-pruebas-fase-IV.md`. Esas pruebas no equivalen a cobertura integral. Permanecen pendientes: métricas de cobertura, carga, instalación limpia, HTTPS y regresión posterior a los filtros REST recientes.

## 6. Comandos reproducibles de comprobación

Ejecutar desde **Git Bash** con Tomcat y MySQL iniciados. Las peticiones con `{}` no insertan viviendas.

### Consultas públicas

```bash
curl -i http://localhost:8080/AlquilaUDB/api/estado
curl -i http://localhost:8080/AlquilaUDB/api/viviendas
```

Se espera HTTP 200 en ambas.

### Operación administrativa sin autenticación

```bash
curl -i -H "Content-Type: application/json" -d '{}' http://localhost:8080/AlquilaUDB/api/viviendas
```

Se espera HTTP 401.

### Administrador con datos inválidos

```bash
curl -i -u admin -H "Content-Type: application/json" -d '{}' http://localhost:8080/AlquilaUDB/api/viviendas
```

`curl` solicitará la contraseña interactivamente. Se espera HTTP 400 porque el contenido está incompleto; no se inserta una vivienda.

### Visitante correctamente autenticado

```bash
curl -i -u visitante -H "Content-Type: application/json" -d '{}' http://localhost:8080/AlquilaUDB/api/viviendas
```

Se espera HTTP 403. Si devuelve HTTP 401, verificar la contraseña y que Tomcat se haya iniciado después de configurar la variable de entorno.

### Antigua clave (sin revelar el secreto)

```bash
read -rsp "Clave antigua: " CLAVE_ANTIGUA
echo
curl -i -H "X-API-Key: $CLAVE_ANTIGUA" -H "Content-Type: application/json" -d '{}' http://localhost:8080/AlquilaUDB/api/viviendas
unset CLAVE_ANTIGUA
```

Se espera HTTP 401 incluso con la clave antigua correcta.

## 7. Restricciones y riesgos conocidos

- **HTTP Basic no cifra las credenciales**: Base64 es una codificación, no un mecanismo de protección. Solo usar esta configuración en localhost; el acceso remoto exige al menos HTTPS y una revisión adicional de seguridad.
- Las credenciales se cargan desde variables de entorno al inicializar Spring. Cambiarlas exige reiniciar el proceso correspondiente.
- Las cuentas están definidas en el servicio de autenticación como usuarios educativos, sin alta de usuarios ni gestión de sesiones.
- Spring 5.3.x y Spring Security 5.8.x son ramas antiguas. Su uso en este proyecto responde a compatibilidad con Java 11, Tomcat 9 y `javax.*`; cualquier despliegue de producción requeriría planificar actualización y mantenimiento.
- El endpoint `/api/estado` todavía indica `"fase":"III"`; es un detalle documental/visual pendiente de actualización, no una prueba de que los controles nuevos estén inactivos.
- No registrar contraseñas, cadenas de autenticación Basic ni datos de acceso en capturas de evidencias o commits.
- Revisar la configuración de credenciales de MySQL antes de cualquier despliegue externo; una base local de desarrollo no debe publicarse con valores predeterminados inseguros.

## 8. Pendientes de calidad y liberación

- [x] Incorporar pruebas unitarias automatizadas para reglas de negocio y autenticación (39 JUnit superadas el 05-12-2026).
- [x] Registrar casos manuales de integración REST y regresión de JSP/JSF y reseñas en la matriz; queda pendiente ampliación de cobertura para filtros recientes.
- [x] Preparar la matriz de trazabilidad documental: `docs/trazabilidad-fase-IV.md`. Pendiente de completar enlaces individuales a capturas y responsables de todo el equipo.
- [x] Preparar README actualizado en el paquete documental. [ ] Verificar en código el indicador `/api/estado` (todavía puede mostrar `fase: III`).
- [x] Preparar manual técnico, guía de instalación y plan de liberación en este paquete. [ ] Ejecutar instalación independiente.
- [ ] Definir un entorno de despliegue seguro (HTTPS, secretos y cuentas) antes de cualquier exposición pública.
- [ ] Registrar commit de documentación y filtros REST; evitar incluir modificación automática de `nb-configuration.xml`.

## 9. Control de versiones

El cambio definitivo que elimina el acceso administrativo por `X-API-Key` se publicó en la rama `fase-iv-spring` con el commit **`0b9bab4`**, mensaje `Completar seguridad por roles y retirar acceso API Key`.

La aplicación conserva cambios anteriores de integración con Spring y del cliente REST en la historia de la misma rama.


**Nota de revisión:** este archivo actualizado es una propuesta documental que debe copiarse al repositorio; no supone que GitHub ya contiene esta versión.

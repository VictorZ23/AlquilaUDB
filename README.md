# AlquilaUDB

## Sistema web de gestión de viviendas para estudiantes universitarios

**Universidad Don Bosco**  
**Asignatura:** Desarrollo de Aplicaciones con Web Frameworks (DWF901)  
**Estudiante:** Carlos Víctor Zaun Gómez  
**Proyecto académico — Fases I, II, III y IV**  
**Versión documentada:** Fase IV; base publicada en `main` y `fase-iv-spring` mediante commit `4a71564` (5 de diciembre de 2026). Los filtros REST posteriores aún requieren confirmar su publicación.

> **Importante — entorno académico local.** Esta versión se ha desarrollado y probado con Java 11, Tomcat 9 y MySQL en `localhost`. Utiliza autenticación HTTP Basic y componentes de Spring 5 / Spring Security 5 que no deben considerarse una configuración lista para producción. Un despliegue externo exige HTTPS, endurecimiento de seguridad y una revisión de dependencias y credenciales.

## 1. Descripción

AlquilaUDB permite consultar y administrar viviendas destinadas a estudiantes universitarios. Incluye registro, listado, búsqueda, actualización y eliminación de viviendas, además de reseñas y calificaciones.

El desarrollo se realizó en cuatro fases incrementales. Los módulos JSP/JDBC, JSF/JPA y REST/JavaScript se conservan y trabajan sobre la misma base de datos. La Fase IV añade integración con Spring, autenticación y autorización por roles, controles de acceso web, protección CSRF en las operaciones administrativas de los formularios y pruebas automatizadas.

## 2. Objetivos y funcionalidades

- Consultar viviendas, precios, habitaciones, disponibilidad y detalles.
- Buscar por título o zona, y filtrar por tipo y disponibilidad desde JSF y desde el cliente REST JavaScript (filtros añadidos y probados localmente).
- Registrar, editar y eliminar viviendas mediante los módulos habilitados.
- Consultar y publicar reseñas con calificaciones.
- Ofrecer servicios REST con HTTP y JSON y un cliente HTML/JavaScript independiente.
- Validar los datos del lado del servidor y gestionar errores HTTP.
- Exigir el rol **ADMIN** para administrar viviendas y preservar las consultas públicas.
- Verificar reglas de negocio y autenticación mediante JUnit 5.

## 3. Tecnologías

| Tecnología | Función |
|---|---|
| Java 11 | Lenguaje y plataforma |
| Apache Maven | Dependencias, pruebas y construcción del WAR |
| Apache NetBeans 11.3 | Entorno utilizado durante el desarrollo |
| Apache Tomcat 9 | Contenedor web compatible con `javax.*` |
| MySQL y XAMPP | Persistencia local |
| JDBC, JSP, JSTL y Servlets | Fase I |
| JSF 2.3, CDI/Weld, JPA e Hibernate 5.6 | Fase II |
| Jersey 2.48, JAX-RS, Jackson y JavaScript `fetch()` | Fase III |
| Spring Context 5.3.39 | Inyección de servicios y reglas de validación de la Fase IV |
| Spring Security Core 5.8.16 | Autenticación y autoridades `ROLE_ADMIN` / `ROLE_VISITANTE` |
| JUnit Jupiter 5.10.2 y Maven Surefire 3.2.5 | Pruebas automatizadas |
| Git y GitHub | Control de versiones y documentación |

**Nota de arquitectura:** esta implementación académica usa **Spring Security Core** para autenticar a los usuarios. La autorización REST se implementa mediante un filtro de Jersey, y la de JSP/JSF mediante controles del lado del servidor y un filtro Servlet propio. **No se ha implementado una cadena completa de filtros de Spring Security para toda la aplicación.**

## 4. Desarrollo por fases

### Fase I — JSP, Servlets y JDBC

Aplicación MVC con listado, detalles, registro, edición, eliminación, validaciones y DAO JDBC. Durante la Fase IV se protegieron las operaciones administrativas, se cambió la eliminación de GET a POST y se incorporaron tokens CSRF en los formularios de escritura.

### Fase II — JSF, CDI, JPA e Hibernate

Listado con filtros AJAX, formularios de registro y edición, detalles, reseñas y entidades persistentes. El DAO JPA utiliza Hibernate y conserva la restricción de no eliminar viviendas con reseñas asociadas. Durante la Fase IV se protegieron los formularios administrativos y se incorporó una pantalla independiente `confirmar-eliminacion.xhtml`, con comprobación de ADMIN y CSRF antes de borrar.

### Fase III — API REST y cliente JavaScript

Servicios Jersey/JAX-RS para consultar, registrar, actualizar y eliminar viviendas y consultar/publicar reseñas. El cliente `cliente-rest.html` ofrece las operaciones en Firefox mediante `fetch()`. Se incorporó además un formulario de filtros combinables por título/zona, tipo de vivienda y disponibilidad; el filtrado se realiza en JavaScript con los datos recuperados mediante la API REST.

La clave compartida `X-API-Key` de esta fase **fue retirada como mecanismo de autorización**. En la versión actual, los cambios administrativos de la API requieren las credenciales del usuario ADMIN.

### Fase IV — Spring, seguridad, calidad y liberación

- `SpringConfig` configura el contexto y detecta los servicios Spring.
- `SpringInicioListener` inicializa el contexto al desplegar la aplicación y lo cierra al detenerla.
- `ReglasViviendaService` valida precio finito y positivo y cantidad positiva de habitaciones; se utiliza al registrar y actualizar por REST.
- `AutenticacionSpringService` lee las credenciales del entorno al iniciar, crea hashes BCrypt y autentica con Spring Security Core. La implementación evita reutilizar instancias `UserDetails` a las que se les hayan borrado las credenciales.
- `SeguridadApiFilter` controla las operaciones protegidas de la API REST.
- `SeguridadWebJsFFilter`, `CsrfVivienda` y las comprobaciones del lado del servidor controlan accesos administrativos en JSP/JSF.
- JUnit 5 prueba reglas de viviendas, decisiones del filtro REST y autenticaciones repetidas.

## 5. Arquitectura resumida

```text
Fase I:   JSP / JSTL --------> ViviendaServlet ---> ViviendaDAO (JDBC) ---> MySQL
Fase II:  JSF ---> Beans CDI ---> ViviendaJpaDAO ---> JPA/Hibernate -------> MySQL
Fase III: HTML/JS ---> Jersey/JAX-RS ---> ViviendaJpaDAO ---> Hibernate --> MySQL
Fase IV:  Spring Context + servicios de validación y autenticación
          Filtro REST (Jersey) + controles web (Servlet/JSF/JSP)
```

Las rutas de administración no dependen únicamente de que un botón esté visible u oculto: el servidor comprueba los permisos. Las consultas y reseñas públicas no requieren iniciar sesión.

## 6. Estructura principal

```text
AlquilaUDB/
├── database/
│   └── alquilaudb.sql
├── docs/
│   ├── api-rest-fase-III.md
│   ├── matriz-pruebas-fase-II.md
│   ├── matriz-pruebas-fase-III.md
│   ├── FASE_IV_SEGURIDAD_Y_PRUEBAS.md
│   ├── matriz-pruebas-fase-IV.md
│   └── ... otros documentos y backlog
├── src/
│   ├── main/
│   │   ├── java/com/alquilaudb/
│   │   │   ├── api/
│   │   │   ├── bean/
│   │   │   ├── controller/
│   │   │   ├── dao/
│   │   │   ├── jpa/
│   │   │   ├── model/
│   │   │   ├── seguridad/
│   │   │   └── spring/
│   │   ├── resources/
│   │   └── webapp/
│   │       ├── cliente-rest.html
│   │       ├── viviendas-jpa.xhtml
│   │       ├── editar-vivienda.xhtml
│   │       ├── registrar-vivienda.xhtml
│   │       ├── confirmar-eliminacion.xhtml
│   │       ├── resenas.xhtml
│   │       ├── css/
│   │       └── archivos JSP
│   └── test/java/com/alquilaudb/
│       ├── api/SeguridadApiFilterTest.java
│       └── spring/servicio/
│           ├── ReglasViviendaServiceTest.java
│           └── AutenticacionSpringServiceTest.java
├── pom.xml
└── README.md
```

La lista resume los archivos principales y no pretende ser un inventario exhaustivo del repositorio.

## 7. Base de datos

La base de datos local se llama `alquilaudb`. El script `database/alquilaudb.sql` permite preparar la estructura inicial.

- **vivienda:** ID, título, tipo, dirección, zona, precio, habitaciones, descripción y disponibilidad.
- **resena:** ID, vivienda relacionada, autor, calificación, comentario y fecha.

Las reseñas están relacionadas con las viviendas. La regla de integridad del módulo JPA impide eliminar una vivienda que tenga reseñas asociadas.

El acceso a la base de datos se configura en los componentes JDBC y en la unidad JPA `AlquilaUDBPU`. **Antes de ejecutar en otra computadora, revisa ambas configuraciones**, el host, el usuario y la contraseña de MySQL. No traslades a un servidor externo cuentas locales sin contraseña ni publiques secretos en Git.

## 8. Instalación local

### 8.1. Requisitos

- JDK 11 instalado y seleccionado en NetBeans/Maven.
- Apache Tomcat 9 y una instalación compatible de NetBeans o Maven.
- MySQL local (durante el desarrollo se utilizó XAMPP).
- Navegador actual, por ejemplo Firefox.

### 8.2. Obtener la versión de la Fase IV

El desarrollo de la Fase IV está en la rama **`fase-iv-spring`**. Para obtenerla directamente:

```bash
git clone -b fase-iv-spring --single-branch https://github.com/VictorZ23/AlquilaUDB.git
```

Si ya clonaste el repositorio, cambia a esa rama antes de compilar. El 5 de diciembre se verificó que `main` y `fase-iv-spring` compartían el commit `4a71564`. Si existen cambios posteriores, comprueba `git log -1 --oneline origin/main` y `origin/fase-iv-spring` antes de afirmar que siguen sincronizadas.

### 8.3. Preparar MySQL

1. Inicia MySQL en XAMPP.
2. Abre phpMyAdmin y prepara la base `alquilaudb` con `database/alquilaudb.sql`.
3. Comprueba que las tablas necesarias estén creadas.
4. Revisa los parámetros de conexión del DAO JDBC y de la unidad JPA `AlquilaUDBPU` para que coincidan con tu instalación.

### 8.4. Configurar los usuarios de prueba

**La API Key antigua ya no se utiliza.** No configures `ALQUILAUDB_API_KEY` para administrar la versión actual.

Configura las siguientes **variables de entorno de usuario o del sistema** en Windows, sin escribir las contraseñas en el código fuente ni en el README:

| Variable | Uso | Requisito |
|---|---|---|
| `ALQUILAUDB_ADMIN_PASSWORD` | Contraseña del usuario `admin` (`ROLE_ADMIN`) | Al menos 12 caracteres |
| `ALQUILAUDB_VISITANTE_PASSWORD` | Contraseña del usuario `visitante` (`ROLE_VISITANTE`) | Al menos 12 caracteres si se habilita |

En Windows 10/11: presiona **Win + R**, escribe `sysdm.cpl`, abre **Opciones avanzadas → Variables de entorno** y crea las variables. Elige valores propios. `visitante` permite probar las denegaciones por rol, pero no tiene permisos de administración.

**Después de configurar o modificar las variables:** detén Tomcat, cierra completamente NetBeans y vuelve a abrirlo antes de iniciar la aplicación. Spring obtiene las credenciales al inicializarse; cambiar una variable en Windows no actualiza automáticamente un proceso Java ya iniciado.

### 8.5. Compilar, probar y ejecutar

En NetBeans:

1. Abre el proyecto Maven.
2. Configura Tomcat 9.
3. Detén Tomcat antes de **Clean and Build**.
4. Ejecuta **Test** o **Clean and Build** y verifica los resultados.
5. Ejecuta el proyecto con **Run**.

Desde una terminal que tenga Maven instalado y disponible en `PATH`:

```bash
mvn clean verify
```

El archivo WAR se genera en:

```text
target/AlquilaUDB-1.0-SNAPSHOT.war
```

En el entorno de desarrollo, NetBeans desplegó la aplicación bajo `/AlquilaUDB`. Si instalas manualmente el WAR con su nombre original en otro Tomcat, el contexto puede llamarse `/AlquilaUDB-1.0-SNAPSHOT`. Para conservar `/AlquilaUDB`, puedes desplegarlo como `AlquilaUDB.war` y ajustar el contexto si es necesario.

**Despliegue local manual del WAR (opcional):** con Tomcat detenido, copia el WAR generado a la carpeta `webapps` de tu instalación de Tomcat. Si deseas conservar el contexto `/AlquilaUDB`, renombra la copia a `AlquilaUDB.war`. Asegúrate antes de que MySQL esté disponible y de que Tomcat herede las variables de entorno administrativas. Inicia Tomcat y comprueba `/AlquilaUDB/api/estado` y `/AlquilaUDB/api/viviendas`. Para evitar conflictos entre despliegues, no mantengas simultáneamente una aplicación configurada desde NetBeans y otra copia manual con el mismo contexto.

**La compilación y el empaquetado fueron comprobados en el entorno local. No se ha acreditado todavía una instalación independiente en otra computadora ni un despliegue de producción.**

## 9. Direcciones locales

Con Tomcat en el puerto 8080 y contexto `/AlquilaUDB`:

| Módulo | Dirección |
|---|---|
| JSP / JDBC | `http://localhost:8080/AlquilaUDB/vivienda` |
| JSF / JPA | `http://localhost:8080/AlquilaUDB/viviendas-jpa.xhtml` |
| Cliente REST | `http://localhost:8080/AlquilaUDB/cliente-rest.html` |
| API activa | `http://localhost:8080/AlquilaUDB/api/estado` |
| Listado JSON | `http://localhost:8080/AlquilaUDB/api/viviendas` |
| Verificación Spring | `http://localhost:8080/AlquilaUDB/spring/estado` |

El endpoint `/api/estado` todavía puede devolver `"fase":"III"`; ese indicador corresponde a su creación en la Fase III y **no significa que falten las implementaciones de la Fase IV**.

## 10. API REST y permisos

**Base:** `http://localhost:8080/AlquilaUDB/api`

| Método | Ruta | Función | Acceso |
|---|---|---|---|
| GET | `/estado` | Estado de API | Público |
| GET | `/viviendas` | Listar | Público |
| GET | `/viviendas/{id}` | Detalle | Público |
| POST | `/viviendas` | Registrar | ADMIN |
| PUT | `/viviendas/{id}` | Actualizar | ADMIN |
| DELETE | `/viviendas/{id}` | Eliminar | ADMIN |
| GET | `/viviendas/{id}/resenas` | Consultar reseñas | Público |
| POST | `/viviendas/{id}/resenas` | Publicar reseña | Público |

La autenticación administrativa se realiza mediante cabecera HTTP `Authorization: Basic`, validada con Spring Security Core. **El servidor no concede permisos por incluir únicamente `X-API-Key`**.

### Ejemplos locales de lectura

```bash
curl -i http://localhost:8080/AlquilaUDB/api/viviendas
curl -i http://localhost:8080/AlquilaUDB/api/viviendas/1/resenas
```

### Comprobación de autenticación sin modificar registros

El siguiente cuerpo JSON está incompleto deliberadamente. Si ADMIN se autentica correctamente, el servidor responde HTTP 400 por faltar el título, sin registrar una vivienda:

```bash
curl -i -u admin -H "Content-Type: application/json" -d '{}' http://localhost:8080/AlquilaUDB/api/viviendas
```

El comando solicita la contraseña de `admin` sin exigir que se escriba en el historial del terminal. Con `visitante` y su contraseña correcta, el mismo POST debe responder HTTP 403 por falta de autorización.

### Códigos de respuesta habituales

| Código | Interpretación |
|---|---|
| 200 | Consulta o actualización correcta, según operación |
| 201 | Recurso creado |
| 204 | Eliminación REST correcta, según operación |
| 400 | Datos inválidos o incompletos |
| 401 | Sin autenticación o credenciales incorrectas |
| 403 | Autenticado sin permisos o solicitud administrativa rechazada por CSRF |
| 404 | Identificador inexistente |
| 409 | Conflicto de integridad, por ejemplo vivienda con reseñas |
| 415 | Tipo de contenido no compatible |
| 503 | Servicio de autenticación no configurado/disponible |

La API entrega respuestas de error JSON en sus rutas. Las páginas JSP/JSF pueden mostrar mensajes de la vista o respuestas del servidor, y no necesariamente el mismo formato JSON.

## 11. Uso de las interfaces

### Cliente REST (`cliente-rest.html`)

Las consultas y reseñas permanecen públicas. En **Administrar viviendas**, introduce el usuario `admin` y su contraseña para crear, editar o eliminar. Las credenciales administrativas no se guardan de forma persistente en `localStorage` por el cliente elaborado en esta fase.

`visitante` puede consultar viviendas, pero no administrar. El cliente REST ahora muestra filtros combinados (título/zona, tipo y «Solo disponibles») y permite limpiarlos. Se incorporó la propiedad JSON `disponible` a la conversión de viviendas en `ViviendaResource.java`, verificada mediante una prueba visual del catálogo local. Deben repetirse las pruebas después de actualizar el servidor o reconstruir el WAR.

### JSP / Servlets

Las consultas son públicas. Los formularios administrativos requieren ADMIN. Para crear o actualizar se envía un POST con token CSRF de sesión. La eliminación **ya no se realiza mediante GET**; se tramita mediante POST protegido. Un enlace antiguo de eliminación por GET debe devolver HTTP 405.

### JSF / JPA

El listado, los filtros y las reseñas son públicos. Registro y edición requieren ADMIN. El botón Eliminar lleva a `confirmar-eliminacion.xhtml`, protegida por ADMIN; su confirmación usa un POST y controles CSRF del servidor. La restricción del DAO impide eliminar viviendas con reseñas asociadas.

## 12. Validaciones

Entre las reglas de negocio y validaciones del proyecto se incluyen texto obligatorio, tipos válidos de vivienda, precios positivos y finitos, cantidad positiva de habitaciones, identificadores válidos, reseñas con calificación permitida y restricciones de integridad.

La Fase IV incorpora `ReglasViviendaService` de Spring en el registro y actualización realizados por la API REST. Las validaciones de JSP/JSF y las restricciones de persistencia siguen teniendo sus propias implementaciones: no debe asumirse que todas las rutas utilizan exactamente el mismo servicio Spring.

## 13. Pruebas realizadas y evidencias

El **5 de diciembre de 2026**, en el entorno de desarrollo, se ejecutaron **39 pruebas JUnit con 0 fallos, 0 errores y 0 omitidas**. Maven completó la compilación y generó `target/AlquilaUDB-1.0-SNAPSHOT.war` con `BUILD SUCCESS`.

La matriz de la Fase IV recoge, entre otras, estas evidencias manuales:

- GET públicos de viviendas, detalles y reseñas con HTTP 200.
- Publicación pública de reseñas mediante REST con HTTP 201 y persistencia posterior.
- Autenticación REST: HTTP 401 sin credenciales, HTTP 403 para VISITANTE intentando administrar y solicitudes de ADMIN aceptadas.
- Autenticaciones consecutivas de ADMIN tras corregir la reutilización de `UserDetails`.
- Acceso administrativo JSP y JSF comprobado con roles; consulta pública conservada.
- Eliminación JSP por GET impedida con HTTP 405.
- POST JSP sin token CSRF rechazado con HTTP 403; formulario legítimo de ADMIN funcionando.
- Eliminación JSF autorizada de registros temporales y persistencia de registros originales comprobada.
- Token CSRF JSF manipulado rechazado, conservando la vivienda; posterior eliminación normal autorizada de la vivienda temporal.

**39 pruebas aprobadas no equivalen a cobertura total del sistema ni a una auditoría de seguridad.** Las pruebas integradas en navegador y las peticiones `curl` complementan la batería automatizada.

Consultar:

- [Manual de usuario — Fase IV](docs/manual-usuario-fase-IV.md).
- [Manual técnico — Fase IV](docs/manual-tecnico-fase-IV.md).
- [Arquitectura — Fase IV](docs/arquitectura-fase-IV.md).
- [Notas de versión — Fase IV](docs/release-notes-fase-IV.md).
- [Trazabilidad — Fase IV](docs/trazabilidad-fase-IV.md).
- [Registro de defectos — Fase IV](docs/registro-defectos-fase-IV.md).
- [Guía de API para la Fase IV](docs/guia-api-fase-IV.md).
- [Matriz de pruebas — Fase IV](docs/matriz-pruebas-fase-IV.md).
- [Seguridad y evidencias — Fase IV](docs/FASE_IV_SEGURIDAD_Y_PRUEBAS.md).
- [Matriz de pruebas — Fase III](docs/matriz-pruebas-fase-III.md).
- [Documentación técnica REST — Fase III](docs/api-rest-fase-III.md).
- [Matriz de pruebas — Fase II](docs/matriz-pruebas-fase-II.md).

## 14. Limitaciones y trabajo futuro

- **Uso local:** HTTP Basic transporta credenciales de forma recuperable si no se utiliza HTTPS. No publicar el proyecto por HTTP en Internet.
- **Seguridad web:** los filtros y controles desarrollados son una solución académica; se requiere una revisión integral de sesiones, CSRF, configuración de cookies, límites de intentos, cabeceras, dependencias y despliegue antes de producción.
- **Dependencias:** la aplicación utiliza versiones antiguas de Spring, Spring Security y otros componentes compatibles con Java 11/Tomcat 9; revisar soporte y actualizaciones antes de una publicación externa.
- **Usuarios de prueba:** credenciales procedentes de variables de entorno; no existe una plataforma completa de gestión de cuentas, recuperación de contraseñas o auditoría de accesos.
- **Datos:** las respuestas REST incluyen `disponible` tras la modificación local de `ViviendaResource.java`; confirmar publicación de ese cambio y revisar otros consumidores de la API.
- **API de estado:** el campo `fase` puede seguir indicando III; es un indicador pendiente de actualización, no un fallo de la API.
- **Reseñas:** falta protección adicional frente a envíos abusivos y moderación.
- **Liberación:** falta validar de manera independiente un entorno limpio, confirmar los últimos cambios en GitHub y recopilar el PDF definitivo con todos los integrantes y evidencias de defensa.

## 15. Conclusión

AlquilaUDB integra JSP, Servlets y JDBC; JSF, CDI, JPA e Hibernate; servicios REST con Jersey y un cliente JavaScript; y, durante la Fase IV, servicios Spring, autenticación por roles, protección de operaciones administrativas y pruebas JUnit.

Las principales funcionalidades se comprobaron en el entorno local y el proyecto genera un archivo WAR. La documentación distingue las evidencias verificadas de los controles que necesitarían revisión adicional antes de utilizar la aplicación en producción.

**Repositorio:** https://github.com/VictorZ23/AlquilaUDB  
**Rama de la Fase IV:** `fase-iv-spring`

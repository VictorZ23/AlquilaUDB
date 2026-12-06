# Arquitectura — AlquilaUDB, Fase IV

**Asignatura:** DWF901 · Universidad Don Bosco
**Corte:** 5 de diciembre de 2026
**Propósito:** explicar las decisiones de integración, límites y responsabilidades; no afirmar migraciones que no se realizaron.

## 1. Vista lógica

```text
[Navegador]
   |-- JSP / JSTL -- Servlets ---------- ViviendaDAO (JDBC) ------+
   |-- JSF / AJAX -- Beans CDI -------- ViviendaJpaDAO ----------+-- MySQL
   |-- HTML + JS -- fetch -- JAX-RS ---- ViviendaJpaDAO ----------+
                              |
                              +-- ReglasViviendaService (Spring Context)
                              +-- SeguridadApiFilter (Jersey)
                                     +-- AutenticacionSpringService
                                         (Spring Security Core, BCrypt)
   |-- Rutas administrativas JSP/JSF -> filtro Servlet, roles y CSRF
```

## 2. Arquitectura por incrementos

| Capa o módulo | Tecnología | Responsabilidad |
|---|---|---|
| Vistas web clásicas | JSP, JSTL | Formularios y navegación tradicional |
| Capa web MVC | Servlet | Recepción y validación de solicitudes JSP |
| Interfaz de componentes | JSF, AJAX, CDI | Catálogo, búsqueda, CRUD, reseñas |
| Persistencia clásica | JDBC y DAO | Acceso de la Fase I |
| Persistencia empresarial | JPA/Hibernate | Entidades, consultas y transacciones |
| Interfaz de integración | Jersey 2 / JAX-RS | Endpoints JSON consumidos por clientes |
| Cliente externo | HTML, CSS, JavaScript `fetch()` | Consultas, filtros, reseñas y administración |
| Servicios transversales | Spring Context 5.3.39 | Inyección y reglas de negocio en operaciones REST |
| Seguridad del servicio | Spring Security Core 5.8.16 + Jersey/Servlet | Credenciales, roles y controles de acceso |
| Datos | MySQL | Viviendas y reseñas compartidas por módulos |

## 3. Por qué no se migró todo a Spring MVC

El incremento académico exige **componentes pertinentes de Spring**, no necesariamente sustituir tecnologías ya desarrolladas. Se conserva JSP/Servlet, JSF/CDI y Jersey para mantener compatibilidad con Java 11, Tomcat 9 y paquetes `javax.*` y evitar una migración disruptiva a Jakarta. Spring Context se aplica a validaciones reales del flujo REST; Spring Security Core interviene en autenticación; la autorización del servicio se ejecuta desde un filtro Jersey y la protección web se aplica con controles de servidor propios.

**Límite declarado:** no se instaló una cadena global de filtros de Spring Security para la totalidad de la aplicación, y las rutas JSP/JSF no llaman necesariamente al mismo servicio de reglas Spring. Ninguna de esas capacidades debe atribuirse al proyecto sin evidencia adicional.

## 4. Seguridad y perfiles

- **PÚBLICO:** consulta del catálogo y detalles; lectura y publicación de reseñas según las reglas existentes.
- **VISITANTE:** cuenta de ensayo con autenticación; no puede administrar viviendas.
- **ADMIN:** puede registrar, editar y eliminar dentro de las restricciones de integridad, validaciones y CSRF de cada módulo.
- **Contraseñas:** obtenidas de variables de entorno, nunca incluidas en el repositorio.
- **HTTP Basic:** suficiente para laboratorio en localhost; **no** permite despliegue remoto seguro sin HTTPS y medidas complementarias.

## 5. Reglas y flujos relevantes

1. El navegador solicita viviendas mediante el endpoint REST GET público.
2. El cliente REST recibe JSON y filtra título/zona, tipo y disponibilidad en JavaScript (no se afirma filtrado en base de datos).
3. Un POST/PUT/DELETE administrativo exige credenciales válidas y `ROLE_ADMIN`.
4. Al registrar/actualizar por API REST se invoca `ReglasViviendaService`, que valida precio y habitaciones antes de persistir.
5. El DAO JPA conserva integridad de datos y la protección de viviendas con reseñas relacionadas.

## 6. Evidencias y referencias

- `docs/matriz-pruebas-fase-IV.md` — pruebas documentadas 39/39, HTTP y navegador.
- `docs/FASE_IV_SEGURIDAD_Y_PRUEBAS.md` — decisiones y riesgos de autenticación.
- `docs/guia-api-fase-IV.md` — contrato REST final y pruebas seguras.
- `docs/trazabilidad-fase-IV.md` — requisitos -> implementación -> verificación.
- Repositorio: https://github.com/VictorZ23/AlquilaUDB

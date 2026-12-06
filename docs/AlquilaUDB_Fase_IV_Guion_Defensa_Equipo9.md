# AlquilaUDB — Guion para la defensa de Fase IV

**Universidad Don Bosco · DWF901 · Grupo 9**  
**Expositor e integrante único:** Carlos Víctor Zaun Gómez  
**Versión del proyecto publicada:** `d14b7e3` (antes de la incorporación de la nueva evidencia de despliegue)  
**Duración propuesta:** 8–10 minutos, ajustable a las instrucciones del docente.

## 1. Apertura (45 segundos)

«Presento AlquilaUDB, un sistema de consulta y administración de viviendas para estudiantes. Este proyecto se desarrolló incrementalmente durante cuatro fases. Soy el único integrante del grupo 9, por lo que la integración, las pruebas, el control de versiones y la documentación que presento corresponden a mi participación individual. En esta Fase IV me concentré en integrar Spring, reforzar la autorización por roles, probar la estabilidad y documentar la liberación.»

## 2. Arquitectura y evolución (1 minuto)

Fase I: JSP/Servlet con JDBC. Fase II: JSF/CDI, JPA/Hibernate. Fase III: Jersey/JAX-RS y cliente HTML/JavaScript. Fase IV: Spring Context 5.3.39 para servicios y Spring Security Core 5.8.16 para autenticación, conservando los módulos y MySQL. Las interfaces no son tres bases de datos distintas: reutilizan la persistencia del proyecto.

**Frase esencial:** «No migré todo a Spring MVC porque eso habría obligado a reescribir módulos funcionales de las fases anteriores. Introduje Spring donde aporta separación de responsabilidades.»

## 3. Spring y reglas de negocio (1 minuto)

Señalar `ReglasViviendaService`: validaciones reutilizables de precio y número de habitaciones, fuera del código de presentación. `AutenticacionSpringService` administra autenticación y perfiles. `SpringConfig` y el listener inicializan el contexto. La seguridad de REST y páginas se integra con filtros, sin afirmar que exista la cadena completa estándar de Spring Security.

## 4. Seguridad (1 minuto)

Distinguir las tres respuestas comprobadas: **401** para POST anónimo; **403** para usuario VISITANTE que intenta administrar; **400** para ADMIN autorizado que envía `{}` sin título. Las acciones administrativas están protegidas en el servidor, no únicamente ocultando botones. Las vistas JSP/JSF tienen defensa CSRF para sus formularios según la implementación documentada. Las credenciales no deben mostrarse durante la exposición.

## 5. Demostración funcional (2 minutos)

1. Abrir catálogo JSF y mostrar búsqueda por título/zona, tipo y disponibilidad; revisar detalle y reseñas.
2. Abrir cliente REST. Mostrar sin filtros; Apartamento; solo disponibles; combinar criterios; búsqueda sin coincidencias; limpiar filtros.
3. Abrir catálogo JSP y detalle. No hacer eliminaciones ni modificaciones sobre datos existentes durante la defensa.
4. Consultar `GET /AlquilaUDB/api/estado` y explicar que responde HTTP 200.

Los conteos 10, 3, 7, 1, 1, 0 y 10 correspondían a un momento anterior; si después se añadió otra vivienda, los totales pueden cambiar. Se debe explicar el criterio, no prometer un conteo fijo.

## 6. Calidad y regresión (1 minuto)

Mostrar la salida NetBeans/Maven: **39 pruebas JUnit**, 0 fallos, 0 errores, `BUILD SUCCESS`, WAR creado. Distribución: SeguridadApiFilterTest 20; AutenticacionSpringServiceTest 6; ReglasViviendaServiceTest 13. Ocho verificaciones API, siete casos REST y seis casos JSP/JSF adicionales. Explicar que los tests automáticos no equivalen a cobertura completa ni certifican producción.

## 7. Despliegue HTTPS temporal (1 minuto)

Mostrar captura desde Samsung Browser con LTE: ngrok permite acceder a Tomcat mediante enlace HTTPS. Antes de exponer AlquilaUDB, una política deny generó HTTP 403 en un puerto ficticio, luego Google OAuth pidió inicio de sesión y la cuenta permitida recibió ERR_NGROK_8012 porque ese puerto no tenía aplicación. Al apuntar a 8080, el catálogo JSF cargó en LTE; filtro y detalle fueron confirmados por el estudiante.

**Advertencia obligatoria:** esto acredita una demostración externa temporal, no alojamiento permanente ni disponibilidad 24/7; el rechazo de una segunda cuenta no fue comprobado de modo independiente.

## 8. Cierre (45 segundos)

«Las cuatro fases están integradas y el repositorio documenta arquitectura, pruebas, errores, manuales y versión. Las ramas remotas `main` y `fase-iv-spring` quedaron sincronizadas en `d14b7e3`. Mi evidencia distingue lo demostrado en localhost, lo verificado mediante HTTPS temporal y lo que requeriría infraestructura permanente. Quedo listo para explicar las decisiones técnicas y responder preguntas.»

## Preguntas probables y respuestas breves

**¿Por qué usar Spring Context y no migrar a Spring MVC?** Para inyectar servicios y separar reglas sin reescribir JSP, JSF y Jersey ya operativos. No se afirma que exista una migración completa a Spring MVC.

**¿Qué diferencia hay entre 401, 403 y 400?** 401: falta autenticación; 403: autenticado pero sin permiso; 400: autorizado, pero datos de entrada inválidos.

**¿Por qué el botón visible «ADMIN» no es una falla por sí solo?** Porque las operaciones de escritura deben comprobar autorización en el servidor; ocultar controles solo sería presentación.

**¿Qué función tiene CSRF?** Evitar que un tercero induzca un formulario de escritura desde una sesión autenticada sin un token válido.

**¿Cuántas pruebas se ejecutaron?** 39 JUnit sin fallos más regresión HTTP y visual manual; no son 39 pruebas end-to-end.

**¿Por qué puede variar el número de viviendas en la demo?** Porque el estado de la base de datos cambió durante pruebas de registro; los conteos anteriores son una fotografía temporal.

**¿Está desplegada permanentemente?** No. Está demostrada mediante un túnel HTTPS temporal desde Tomcat local. Un despliegue estable exige alojamiento, disponibilidad, respaldo, hardening y HTTPS gestionado.

**¿Qué aporta Google OAuth si hay ADMIN/VISITANTE en la app?** Es una barrera adicional en el punto de entrada externo; no sustituye la autorización ADMIN/VISITANTE dentro de AlquilaUDB.

**¿Cuál es el principal límite de la evidencia?** No hubo auditoría de seguridad en producción, prueba independiente de un correo no autorizado, despliegue persistente ni una defensa docente certificada.

## Checklist antes de exponer

- [ ] Verificar Tomcat, MySQL y el catálogo en localhost.
- [ ] Confirmar que el authtoken previamente expuesto fue revocado y sustituido.
- [ ] Mantener ngrok HTTPS protegido; no compartir la URL sin explicar que es temporal.
- [ ] Abrir las capturas y el informe PDF; no mostrar claves ni tokens.
- [ ] Tener a mano `git log -1` y `docs/matriz-pruebas-fase-IV.md`.
- [ ] Preparar filtros y detalle con datos no sensibles.
- [ ] Mostrar el resultado de JUnit y explicar sus límites.
- [ ] Confirmar requisitos de entrega, Sprint Review y composición individual del grupo 9 con el docente.

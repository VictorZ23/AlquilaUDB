# Matriz de trazabilidad — DWF901 / AlquilaUDB Fase IV

**Base:** documento docente `DWF901_Ruta_de_Aprendizaje.pdf`, Proyecto Fase 4 (30 %).
**Leyenda:** V=verificado en registros/pruebas; D=documentado, no publicado aún; P=pendiente de acreditación final.

| ID | Requisito de guía | Implementación / archivo | Evidencia | Estado |
|---|---|---|---|---|
| RQ-01 | Consolidar alcance, backlog y trazabilidad | Tablero Trello AlquilaUDB, este documento | tarjetas F1-F4 y comentarios | D; falta completar responsables/criterios |
| RQ-02 | Integración Spring con propósito | `SpringConfig`, `ReglasViviendaService`, `ViviendaResource` | SPR-01/02, 13 JUnit | V |
| RQ-03 | Inyección, responsabilidades y justificación | `SpringInicioListener`, `docs/arquitectura-fase-IV.md` | endpoint `/spring/estado` y registro Tomcat | V/D |
| RQ-04 | Autenticación y autorización por roles | `AutenticacionSpringService`, `SeguridadApiFilter` | API-07/08/09/10/11 y 26 JUnit | V |
| RQ-05 | Proteger JSP/JSF y CSRF | filtros web/servlet, `CsrfVivienda`, formularios JSF/JSP | JSP-02 a 09; JSF-02 a 14 | V |
| RQ-06 | Manejo de errores/validación | recursos REST, filtros, servicios, mappers JSON | 400/401/403/404/409 documentados | V en casos probados |
| RQ-07 | Matriz de pruebas y corrección de defectos | `matriz-pruebas-fase-IV.md`, `registro-defectos-fase-IV.md` | 39/39 JUnit, defectos corregidos | V/D |
| RQ-08 | Integración de cliente REST y API | `cliente-rest.html`, `ViviendaResource.java` | CLI-01 a 09; screenshot de filtros | V parcial; requiere regresión final |
| RQ-09 | Desplegar producto accesible | `target/AlquilaUDB-1.0-SNAPSHOT.war`, Tomcat local | BUILD SUCCESS, Firefox local | V local / P externo |
| RQ-10 | Manual técnico e instalación | `manual-tecnico-fase-IV.md`, `README.md` | instrucciones replicables | D; instalación limpia P |
| RQ-11 | Manual de usuario/guía API/arquitectura | archivos en `docs/` de este paquete | verificación documental | D; publicar |
| RQ-12 | Release Notes y versión liberada | `release-notes-fase-IV.md` | base commit `4a71564`, cambios posteriores | D; commit final P |
| RQ-13 | PDF de evidencias, integrantes y enlaces | PDF del paquete de cierre | captura + pruebas + enlaces | D; integrantes y capturas adicionales P |
| RQ-14 | Defensa virtual por roles y componentes | guion en `plan-entrega-fase-IV.md` | no hay registro de defensa final | P |

## Enlaces de trazabilidad

- Código: https://github.com/VictorZ23/AlquilaUDB
- Tablero: https://trello.com/b/RFd2vHDY/%F0%9F%9A%80-alquilaudb-proyecto-dwf901
- Fase IV / Spring: https://trello.com/c/dbsUOK0H/14-f4-integrar-spring-con-arquitectura-compatible
- Fase IV / Seguridad: https://trello.com/c/m150885y/15-f4-autenticaci%C3%B3n-y-autorizaci%C3%B3n-por-roles
- Fase IV / Calidad: https://trello.com/c/U1SKUxKa/16-f4-calidad-pruebas-de-regresi%C3%B3n-y-defectos
- Filtros REST: https://trello.com/c/Jr1hB7jw/19-f3-implementar-filtros-combinados-en-el-cliente-rest

## Regla de cierre

No marcar un requisito como comprobado por la sola existencia de una captura o un archivo. Los ejemplos locales y pruebas anteriores son evidencia de sus escenarios específicos. Quedan por recabar integrantes, responsabilidades individuales, confirmación del último commit y demostración final.

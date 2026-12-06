# Registro de defectos y correcciones — AlquilaUDB Fase IV

**Procedencia:** casos de prueba y comentarios de Trello del 5 de diciembre de 2026. Se documentan hallazgos reales, sin inventar tickets ni severidades auditadas.

| ID | Problema observado | Impacto | Corrección/verificación | Estado |
|---|---|---|---|---|
| DEF-01 | Reutilización de `UserDetails` cuya contraseña se borraba tras autenticar | Autenticaciones administrativas sucesivas podían fallar | Evitada la reutilización de objetos; API-12: tres POST autenticados consecutivos responden 400 por datos inválidos, no 401; seis JUnit de autenticación | Corregido y probado |
| DEF-02 | Eliminación de vivienda por solicitud GET en flujo JSP | Riesgo de operación destructiva sin intención inequívoca | Bloqueada con HTTP 405; eliminación se traslada a POST con CSRF; pruebas JSP-06/07 | Corregido y probado |
| DEF-03 | Token CSRF manipulado en JSF podía dejar el ID sin mostrar en la página de rechazo | Experiencia de error/confusión | Commit `8158325`; se conserva el ID 29, no se elimina con token inválido, limpieza normal posterior con ADMIN | Corregido y probado |
| DEF-04 | Apariencia distinta entre JSP, JSF y cliente REST | Inconsistencia de interfaz | CSS compartido y renovación de vistas; commit `4a71564` en ambas ramas | Corregido y publicado |
| DEF-05 | Cliente REST no tenía filtros equivalentes a JSF ni JSON `disponible` | Limitación de búsqueda e información | Formulario JavaScript y propiedad JSON; captura visual y confirmación de funcionamiento | Implementado localmente; publicar y repetir pruebas |

## Pendientes de riesgo (no confundir con defectos confirmados)

- Revisar controles de seguridad antes de exposición a Internet (HTTP Basic solo en localhost).
- Ejecutar regresión completa tras la mejora de filtros REST, incluida validación del JSON.
- Acreditar instalación limpia en otro equipo cuando sea exigida.
- Confirmar compatibilidad de configuración de MySQL/JPA/JDBC con base importada.
- Completar el registro de observaciones de docente y del resto del equipo si existen.

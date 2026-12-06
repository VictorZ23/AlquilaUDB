# Plan de cierre y defensa — Fase IV (DWF901)

## Evidencia ya registrada

- Integración de Spring en una operación real, no solo en endpoint demostrativo.
- Autenticación ADMIN/VISITANTE y denegaciones HTTP 401/403; validación 400.
- Seguridad JSP/JSF/CSRF con pruebas manuales y eliminación autorizada.
- 39 pruebas JUnit aprobadas; WAR `BUILD SUCCESS` en compilación previa a filtros REST.
- Módulos JSP/JSF/REST visualmente unificados; cliente REST muestra filtros combinables.
- `main` y `fase-iv-spring` sincronizadas al commit `4a71564` antes de la mejora de filtros.

## Última comprobación en el equipo local

1. Compilar y ejecutar pruebas (`mvn clean verify`) con los dos archivos REST modificados.
2. Probar en Firefox todos los filtros: sin filtros, título, zona, tipo, solo disponibles y combinados; verificar botones de detalle y administración.
3. Consultar GET `/api/viviendas` y conservar muestra con `disponible`, sin exponer datos sensibles.
4. Confirmar HTTP 200 públicos, 401 anónimo, 403 VISITANTE y 400 ADMIN inválido en la versión final.
5. Revisar `git status` y `git diff --check`; no incluir el cambio incidental `nb-configuration.xml`.
6. Publicar primero la rama y luego promocionar a `main` solo mediante fast-forward validado.
7. Completar en el PDF la lista de todos los integrantes del equipo y funciones reales.
8. Añadir evidencias finales de pantalla, logs y confirmación de commit final; entregarlo por Aula Digital según la consigna.
9. Confirmar con el docente cómo debe proporcionarse acceso al entorno de demostración. No exponer HTTP Basic en Internet.

## Guion sugerido para Sprint Review (orden de presentación)

| Paso | Demostración | Qué explicar |
|---|---|---|
| 1 | Introducción y README | Alcance de cuatro fases y repositorio |
| 2 | JSP + JSF | Persistencia, filtros AJAX, permisos y CSRF |
| 3 | Cliente REST | Lectura de viviendas, filtros, detalle y reseñas |
| 4 | Acceso por roles | ADMIN permite escritura; VISITANTE recibe 403; anónimo 401 |
| 5 | Spring | Endpoint de estado y validación en POST/PUT real |
| 6 | Pruebas | 39 JUnit y casos negativos de seguridad |
| 7 | Paquete de liberación | WAR, manuales, trazabilidad, Release Notes y limitaciones |

**Participación:** asignar los pasos a integrantes reales y guardar evidencia de quién realizó cada contribución. No inventar nombres ni actividades individuales.

## Git: publicación segura tras revisar cambios

```bash
git status --short
git diff --check
# Tras copiar/extraer la documentación a la raíz del repositorio:
git add README.md docs/
git add src/main/webapp/cliente-rest.html src/main/java/com/alquilaudb/api/ViviendaResource.java
git diff --cached --check
git diff --cached --stat
git commit -m "Cerrar documentacion y filtros REST de Fase IV"
git push origin fase-iv-spring
git fetch origin
git merge-base --is-ancestor origin/main fase-iv-spring && git push origin fase-iv-spring:main
```

**Advertencia:** esos comandos suponen que revisaste el contenido y que no hay conflictos o cambios concurrentes. Si `git merge-base` falla, no forzar `main`. Si el último commit ya fue creado antes de copiar todo, no crear otro sin revisar `git status`.

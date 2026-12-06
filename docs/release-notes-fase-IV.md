# Release Notes — AlquilaUDB Fase IV

**Versión académica:** cierre propuesto Fase IV · 05-12-2026
**Estado:** candidato a liberación académica (*release candidate*), no validado para producción pública.
**Repositorio:** https://github.com/VictorZ23/AlquilaUDB

## 1. Resumen

Se consolidan los módulos de las Fases I-III y se incorpora Spring Context para validar reglas de negocio en el flujo REST, Spring Security Core para autenticación por roles, protección de operaciones JSP/JSF/REST, pruebas sistemáticas y una presentación visual unificada.

## 2. Funcionalidades y cambios

- Validación del precio y habitaciones mediante `ReglasViviendaService` para altas y modificaciones REST.
- Autenticación ADMIN/VISITANTE y control por roles; se retiró autorización administrativa por `X-API-Key`.
- Controles JSP/JSF de acceso y CSRF, incluida confirmación de eliminación JSF con identificador conservado.
- Corrección de fallo de autenticaciones repetidas por reutilización de objetos `UserDetails`.
- 39 pruebas JUnit aprobadas y generación de WAR verificada el 5 de diciembre de 2026 **antes** de los últimos filtros REST.
- Unificación visual JSP, JSF y REST mediante `alquila-final.css`, commit `4a71564` (integrado a ambas ramas entonces).
- Adición local posterior de buscador REST por título/zona, tipo de vivienda y disponibilidad, con `disponible` en el JSON.

## 3. Compatibilidad

Java 11, Maven, Tomcat 9, MySQL/XAMPP, `javax.*`, Jersey 2, JSF 2.3, Spring 5.3.39, Spring Security Core 5.8.16, Hibernate 5.6.15.Final. No se declara migración a Jakarta ni integración completa de Spring MVC.

## 4. Correcciones destacadas

| Área | Corrección | Referencia |
|---|---|---|
| Autenticación | Evitar fallo de autenticaciones repetidas | matriz de pruebas AUT-03 / API-12 |
| JSP | Impedir eliminación por GET y exigir protección CSRF | JSP-06 / JSP-07 |
| JSF | Rechazo de token CSRF inválido y conservación del ID | JSF-10 a JSF-13, commit `8158325` |
| UI | Estilo compartido entre módulos | commit `4a71564` |
| REST | Filtros combinados y campo `disponible` | CLI-05 a CLI-09; publicación pendiente |

## 5. Limitaciones conocidas

- Entorno acreditado: **localhost**, no producción.
- HTTP Basic requiere HTTPS para tráfico remoto; falta una revisión integral de seguridad para Internet.
- Faltan pruebas de instalación limpia independiente y métricas de cobertura/carga.
- El indicador `/api/estado` puede seguir mostrando `fase: III` por origen histórico del endpoint.
- La matriz de pruebas anterior no cubre todas las combinaciones de filtros REST recientes; repetir verificaciones después de compilación final.
- Las reseñas públicas podrían requerir moderación/control de abuso en una implementación real.

## 6. Evidencias y procedencia

- Commit de base confirmado en ambas ramas: `4a71564` (05-12-2026).
- Fecha de pruebas JUnit 39/39 y WAR: 05-12-2026.
- Captura local de filtros REST disponible en PDF de evidencias; usuario confirmó «Funciona».
- Documentación adicional generada para revisión y publicación. **No se afirma que esté subida al repositorio.**

## 7. Antes de declarar liberación definitiva

- [ ] Ejecutar `mvn clean verify` después de incorporar el buscador REST y guardar salida.
- [ ] Probar filtros (vacío, cada uno y combinaciones) y acceso administrativo tras los cambios.
- [ ] Publicar únicamente archivos del producto/documentación revisados y sincronizar `main` mediante fast-forward.
- [ ] Completar nombres de integrantes, responsabilidades, enlaces a evidencias y presentación de defensa.
- [ ] Comprobar acceso al entorno de demostración del docente y, si se exige, instalación independiente segura.

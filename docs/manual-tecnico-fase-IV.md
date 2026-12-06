# Manual técnico y de instalación — AlquilaUDB Fase IV

**Alcance:** instalación de demostración académica local; Java 11, Maven, Tomcat 9, MySQL.
**Estado:** procedimiento documentado; una instalación desde cero en otro equipo aún no está acreditada.

## 1. Requisitos

- JDK 11 (`java -version`), Maven disponible (`mvn -version`) o proyecto Maven abierto desde NetBeans.
- Tomcat 9; puertos configurados y aplicación `javax.*` compatible.
- MySQL/XAMPP y script `database/alquilaudb.sql` del repositorio.
- Navegador moderno, preferentemente Firefox.
- Acceso al repositorio GitHub y copia de los archivos del proyecto.

## 2. Clonación y preparación de datos

```bash
git clone https://github.com/VictorZ23/AlquilaUDB.git
cd AlquilaUDB
git fetch origin
git log -1 --oneline origin/main
git log -1 --oneline origin/fase-iv-spring
```

Utilizar la rama con los cambios más recientes **comprobados**, no presumir que están sincronizadas. Importar `database/alquilaudb.sql` en una instancia local de MySQL. Revisar por separado la configuración JDBC y `AlquilaUDBPU` (JPA). No subir credenciales de conexión al repositorio.

## 3. Configuración de usuarios de prueba

Definir en Windows (Opciones avanzadas del sistema -> Variables de entorno), con contraseñas propias de al menos 12 caracteres:

| Variable | Rol |
|---|---|
| `ALQUILAUDB_ADMIN_PASSWORD` | usuario `admin`, autoridad `ROLE_ADMIN` |
| `ALQUILAUDB_VISITANTE_PASSWORD` | usuario `visitante`, autoridad `ROLE_VISITANTE` |

Cerrar NetBeans y detener Tomcat; volver a abrirlos para heredar las variables. **Nunca escribir valores reales en commits, comandos visibles, PDF ni capturas**. `ALQUILAUDB_API_KEY` está obsoleta y ya no autoriza operaciones administrativas.

## 4. Compilar y desplegar

En NetBeans: configurar servidor Tomcat 9, detenerlo, ejecutar *Clean and Build* y luego *Run*. En terminal, con Maven instalado:

```bash
mvn clean verify
```

Validar `BUILD SUCCESS` y el WAR `target/AlquilaUDB-1.0-SNAPSHOT.war`. Si se despliega manualmente en `webapps` bajo el nombre `AlquilaUDB.war`, el contexto esperado es `/AlquilaUDB`; si se mantiene el nombre original, el contexto puede cambiar. No ejecutar simultáneamente dos despliegues con el mismo contexto.

## 5. Lista de comprobación local

| URL local | Esperado |
|---|---|
| `/AlquilaUDB/vivienda` | Catálogo público JSP |
| `/AlquilaUDB/viviendas-jpa.xhtml` | Catálogo JSF con búsquedas |
| `/AlquilaUDB/cliente-rest.html` | Cliente REST y filtros combinables |
| `/AlquilaUDB/api/estado` | JSON, HTTP 200 |
| `/AlquilaUDB/api/viviendas` | Listado JSON, HTTP 200 |
| `/AlquilaUDB/spring/estado` | Spring activo |

Ejecutar pruebas de humo GET públicas y una prueba negativa administrativa con credenciales inexistentes, sin insertar registros. Comprobar además una operación administrativa con usuario ADMIN en entorno local de prueba.

## 6. API y validación de seguridad

Consultar `docs/guia-api-fase-IV.md`. Pruebas sin cambios de datos:

```bash
curl -i http://localhost:8080/AlquilaUDB/api/estado
curl -i http://localhost:8080/AlquilaUDB/api/viviendas
curl -i -H 'Content-Type: application/json' -d '{}' http://localhost:8080/AlquilaUDB/api/viviendas
curl -i -u visitante -H 'Content-Type: application/json' -d '{}' http://localhost:8080/AlquilaUDB/api/viviendas
curl -i -u admin -H 'Content-Type: application/json' -d '{}' http://localhost:8080/AlquilaUDB/api/viviendas
```

Los dos primeros deberían devolver HTTP 200. Los POST deberían producir HTTP 401 sin autenticación, HTTP 403 con VISITANTE válido y HTTP 400 con ADMIN válido pero JSON `{}` inválido. Los últimos dos comandos solicitan la contraseña de modo interactivo. No implican crear viviendas.

## 7. Respaldo y recuperación

- Crear un respaldo de base de datos antes de importar cambios o probar eliminaciones (ej. exportación de phpMyAdmin a SQL).
- Conservar un commit estable de Git y etiquetar una liberación **solo después** de verificarla.
- Si la aplicación falla, revisar Tomcat `logs`, Java/JDK, variables de entorno, conectividad y configuración MySQL/JPA/JDBC; restablecer un respaldo en entorno separado.
- No borrar datos de producción para repetir pruebas académicas.

## 8. Restricciones de despliegue

Las credenciales HTTP Basic se codifican, no se cifran. **No exponer el sistema a Internet sobre HTTP sin TLS**. Requeriría HTTPS, control de sesiones, revisión de CSRF de todos los flujos, protección frente a abuso, actualización de dependencias y configuración segura de Tomcat/MySQL. Este documento no acredita despliegue de producción ni prueba independiente en otro equipo.

## 9. Verificación de entrega

Antes de la defensa: comprobar `git diff --check`, volver a correr `mvn clean verify` tras los filtros recientes, verificar URLs, guardar evidencias sin secretos, registrar commit/hash final y confirmar la disponibilidad del entorno de demostración para el docente.

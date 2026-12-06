# Guía de consumo de API — AlquilaUDB Fase IV

**Base local ilustrativa:** `http://localhost:8080/AlquilaUDB/api` (el contexto puede variar).
**Formato:** JSON para solicitudes/respuestas REST. No se afirma una especificación OpenAPI certificada.

## Operaciones

| Verbo | Ruta | Requiere ADMIN | Resultado habitual |
|---|---|---|---|
| GET | `/estado` | No | 200 |
| GET | `/viviendas` | No | 200 |
| GET | `/viviendas/{id}` | No | 200/404 |
| POST | `/viviendas` | Sí | 201/400/401/403 |
| PUT | `/viviendas/{id}` | Sí | 200/400/401/403/404 |
| DELETE | `/viviendas/{id}` | Sí | 204/401/403/404/409 |
| GET | `/viviendas/{id}/resenas` | No | 200/404 |
| POST | `/viviendas/{id}/resenas` | No | 201/400/404 |

### Consultar viviendas

```bash
curl -i http://localhost:8080/AlquilaUDB/api/viviendas
```

La representación de vivienda incorpora `disponible` después de la reciente actualización de `ViviendaResource.java`. Verificar en el JSON real de la versión desplegada, pues el cambio puede estar todavía solo en el equipo local.

### Probar accesos sin insertar datos

```bash
curl -i -H 'Content-Type: application/json' -d '{}' http://localhost:8080/AlquilaUDB/api/viviendas
curl -i -u visitante -H 'Content-Type: application/json' -d '{}' http://localhost:8080/AlquilaUDB/api/viviendas
curl -i -u admin -H 'Content-Type: application/json' -d '{}' http://localhost:8080/AlquilaUDB/api/viviendas
```

- Sin credenciales: 401.
- Visitante autenticado: 403.
- Admin autenticado con cuerpo inválido: 400 (validación, no inserción).

Con `-u` sin contraseña, `curl` la solicita sin mostrarla en el historial.

### Códigos frecuentes

200 consulta/actualización, 201 creación, 204 eliminación, 400 validación, 401 falta/error de autenticación, 403 rol insuficiente o protección CSRF aplicable, 404 recurso no encontrado, 409 restricción de integridad, 415 formato no compatible, 503 autenticación sin configuración/servicio. Los códigos dependen de operación y caso real.

### Seguridad

La cabecera obsoleta `X-API-Key` no autoriza operaciones administrativas. Se utiliza HTTP Basic validado con Spring Security Core y autorización en filtros del servidor. El laboratorio no ofrece seguridad adecuada para publicación remota sin HTTPS y otras medidas de endurecimiento.

### Alcance de los filtros del cliente REST

El navegador obtiene el listado y filtra **en el cliente** por título/zona, tipo y disponibilidad. No se han añadido parámetros `zona`, `tipo` o `disponible` al endpoint REST: documentarlos como parámetros del servidor sería incorrecto.

**Referencia ampliada de Fase III:** `docs/api-rest-fase-III.md`, cuyos ejemplos históricos basados en X-API-Key deben interpretarse según la autenticación vigente de Fase IV.

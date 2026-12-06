# Manual de usuario — AlquilaUDB Fase IV

**Público destinatario:** estudiantes que consultan viviendas y usuarios autorizados de administración.
**Entorno mostrado:** navegador Firefox con Tomcat local.

## 1. Ingreso

Abrir la aplicación en el contexto configurado de Tomcat. Las direcciones habituales del laboratorio son:

- JSP: `http://localhost:8080/AlquilaUDB/vivienda`
- JSF: `http://localhost:8080/AlquilaUDB/viviendas-jpa.xhtml`
- Cliente REST: `http://localhost:8080/AlquilaUDB/cliente-rest.html`

Estas URL son locales. Si se desplegó con otro nombre, sustituir `/AlquilaUDB` por el contexto efectivo.

## 2. Consultar viviendas (público)

1. Abrir *Cliente REST* desde la navegación o acceder a su URL.
2. Pulsar **Actualizar viviendas** si es necesario.
3. Revisar las tarjetas con título, categoría, zona, precio y estado disponible/no disponible.
4. Pulsar **Ver detalle y reseñas** para consultar información adicional.

## 3. Buscar y combinar filtros en el cliente REST

1. Escribir una palabra en **Título o zona**, por ejemplo parte del nombre de una vivienda o de una ubicación.
2. Elegir un **Tipo de vivienda** en el desplegable; dejar *Todos* si no quiere restringir por tipo.
3. Activar **Solo disponibles** para ocultar las viviendas no disponibles.
4. Pulsar **Buscar**. Los filtros pueden combinarse.
5. Pulsar **Limpiar filtros** para volver al catálogo completo.

El filtrado se realiza en JavaScript sobre el catálogo recibido por la API: esto no implica un filtro SQL en el servidor. La captura del 5 de diciembre muestra el formulario y 10 de 10 viviendas visibles sin filtros activos.

## 4. Reseñas

Abrir el detalle de una vivienda; consultar reseñas y, si el formulario lo permite, publicar autor, puntuación y comentario dentro de los rangos válidos. Las reseñas son públicas según el diseño del módulo. Evitar datos personales en los comentarios.

## 5. Administración de viviendas

1. Entrar a **Administrar viviendas**.
2. Introducir usuario `admin` y su contraseña de prueba entregada por el responsable del entorno (la documentación no contiene credenciales reales).
3. Crear o editar una vivienda rellenando los campos obligatorios, precio y habitaciones válidos.
4. Cuando corresponda, modificar el estado de disponibilidad.
5. Eliminar únicamente registros autorizados. La integridad de reseñas puede impedir una eliminación.

El usuario `visitante` **no** puede administrar viviendas. Si recibe HTTP 403, es una denegación esperada, no un fallo del catálogo. Si recibe 401, revisar usuario y contraseña. El servidor comprueba permisos: los controles visibles en pantalla no sustituyen la autorización.

## 6. JSP y JSF

En el catálogo JSP se dispone de flujo clásico de consulta y formularios administrativos. El módulo JSF ofrece búsqueda y filtros AJAX, formularios y una pantalla específica de confirmación de eliminación. Los formularios protegidos pueden solicitar un nuevo token CSRF después de iniciar una sesión distinta o recargar la página.

## 7. Problemas frecuentes

| Mensaje o situación | Qué hacer |
|---|---|
| No aparecen viviendas | Comprobar Tomcat/MySQL y pulsar Actualizar viviendas. |
| HTTP 401 | Revisar credenciales; no poner contraseñas en URL. |
| HTTP 403 | Iniciar sesión con ADMIN para operaciones restringidas; no deshabilitar la seguridad. |
| Datos no válidos / 400 | Completar título, precio y habitaciones válidos. |
| Error 409 o rechazo de eliminación | La vivienda puede tener reseñas relacionadas; consultar al administrador. |
| Error de token CSRF | Volver a cargar el formulario y repetir desde su ruta autorizada. |
| Filtros sin resultados | Pulsar Limpiar filtros y probar criterios más amplios. |

## 8. Buenas prácticas

No compartir contraseñas, no publicar capturas que expongan credenciales y no utilizar registros de otras personas para ensayos de eliminación. Esta es una instalación académica local, no un portal de producción pública.

<%--
    Document   : viviendas
    Fase IV: eliminacion via POST y token CSRF por sesion.
--%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>

<!DOCTYPE html>
<html>
    <head>
        <meta charset="UTF-8">
        <title>Viviendas disponibles</title>
    </head>
    <body>
        <h1>Viviendas disponibles</h1>

        <c:if test="${param.mensaje == 'creada'}">
            <p><strong>La vivienda fue registrada correctamente.</strong></p>
        </c:if>
        <c:if test="${param.mensaje == 'actualizada'}">
            <p><strong>La vivienda fue actualizada correctamente.</strong></p>
        </c:if>
        <c:if test="${param.mensaje == 'eliminada'}">
            <p><strong>La vivienda fue eliminada correctamente.</strong></p>
        </c:if>
        <c:if test="${param.mensaje == 'error'}">
            <p><strong>Ocurrió un error al realizar la operación.</strong></p>
        </c:if>

        <p>
            <a href="${pageContext.request.contextPath}/formulario-vivienda.jsp">
                Agregar vivienda
            </a>
        </p>

        <c:choose>
            <c:when test="${empty viviendas}">
                <p>No hay viviendas registradas.</p>
            </c:when>
            <c:otherwise>
                <table border="1">
                    <thead>
                        <tr>
                            <th>ID</th>
                            <th>Título</th>
                            <th>Tipo</th>
                            <th>Dirección</th>
                            <th>Zona</th>
                            <th>Precio</th>
                            <th>Habitaciones</th>
                            <th>Disponible</th>
                            <th>Acciones</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="vivienda" items="${viviendas}">
                            <tr>
                                <td><c:out value="${vivienda.id}"/></td>
                                <td><c:out value="${vivienda.titulo}"/></td>
                                <td><c:out value="${vivienda.tipo}"/></td>
                                <td><c:out value="${vivienda.direccion}"/></td>
                                <td><c:out value="${vivienda.zona}"/></td>
                                <td>$<c:out value="${vivienda.precio}"/></td>
                                <td><c:out value="${vivienda.habitaciones}"/></td>
                                <td>
                                    <c:choose>
                                        <c:when test="${vivienda.disponible}">Sí</c:when>
                                        <c:otherwise>No</c:otherwise>
                                    </c:choose>
                                </td>
                                <td>
                                    <a href="${pageContext.request.contextPath}/vivienda?accion=detalle&amp;id=${vivienda.id}">Ver detalle</a>
                                    |
                                    <a href="${pageContext.request.contextPath}/vivienda?accion=editar&amp;id=${vivienda.id}">Editar</a>
                                    |
                                    <form action="${pageContext.request.contextPath}/vivienda"
                                          method="post"
                                          style="display:inline"
                                          onsubmit="return confirm('¿Seguro que deseas eliminar esta vivienda?');">
                                        <input type="hidden" name="accion" value="eliminar">
                                        <input type="hidden" name="id" value="${vivienda.id}">
                                        <input type="hidden" name="csrfToken"
                                               value="<%= com.alquilaudb.seguridad.CsrfVivienda.obtenerToken(request) %>">
                                        <button type="submit">Eliminar</button>
                                    </form>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </c:otherwise>
        </c:choose>
    </body>
</html>

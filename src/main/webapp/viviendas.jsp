
<%--
    AlquilaUDB - Listado JSP
    Fase IV: eliminación mediante POST con token CSRF.
    Diseño visual final.
--%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>

<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Catálogo JSP - AlquilaUDB</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/alquila-final.css">

    <style>
        body.pagina-jsp {
            margin: 0;
            background: #f2f6f9;
            color: #122e43;
            font: 16px/1.6 "Segoe UI", Arial, sans-serif;
        }

        .pagina-jsp .hero-app h1 {
            color: #fff !important;
        }

        .pagina-jsp .hero-app p {
            color: #e2f3f5;
        }

        .pagina-jsp .contenido-jsp {
            margin: 24px auto;
        }

        .pagina-jsp .tarjeta-jsp {
            background: #fff;
            border: 1px solid #dce7ed;
            border-radius: 16px;
            padding: clamp(18px, 3vw, 30px);
            box-shadow: 0 12px 35px rgba(25, 55, 75, .07);
            margin-bottom: 20px;
        }

        .pagina-jsp .tarjeta-jsp h2 {
            color: #10354c;
            margin: 0 0 6px;
            font-size: 23px;
        }

        .pagina-jsp .texto-ayuda {
            color: #4b6474;
            margin: 0 0 18px;
        }

        .pagina-jsp .barra-acciones {
            display: flex;
            flex-wrap: wrap;
            justify-content: space-between;
            align-items: center;
            gap: 15px;
            margin-bottom: 20px;
        }

        .pagina-jsp .boton-jsp {
            display: inline-block;
            padding: 10px 16px;
            min-height: 42px;
            box-sizing: border-box;
            background: #14617a;
            border: 1px solid #0a455a;
            border-radius: 9px;
            color: #fff;
            font: inherit;
            font-size: 14px;
            font-weight: 700;
            text-decoration: none;
            cursor: pointer;
            text-align: center;
        }

        .pagina-jsp .boton-jsp:hover {
            background: #0a455a;
        }

        .pagina-jsp .boton-secundario {
            background: #eef6f8;
            border-color: #bed5db;
            color: #124b60;
        }

        .pagina-jsp .boton-secundario:hover {
            background: #daeaf0;
        }

        .pagina-jsp .boton-peligro {
            background: #fff1f3;
            border-color: #e3b6bf;
            color: #9e2740;
        }

        .pagina-jsp .boton-peligro:hover {
            background: #fbdce2;
        }

        .pagina-jsp .tabla-scroll-jsp {
            width: 100%;
            overflow-x: auto;
            border: 1px solid #dce7ed;
            border-radius: 11px;
        }

        .pagina-jsp .tabla-jsp {
            width: 100%;
            min-width: 930px;
            border-collapse: collapse;
            background: #fff;
            font-size: 13px;
        }

        .pagina-jsp .tabla-jsp th {
            padding: 14px 10px;
            background: #18465f !important;
            color: #fff !important;
            text-align: left;
            white-space: nowrap;
        }

        .pagina-jsp .tabla-jsp td {
            padding: 13px 10px;
            border-bottom: 1px solid #e7eef2;
            vertical-align: middle;
            overflow-wrap: anywhere;
        }

        .pagina-jsp .tabla-jsp tbody tr:nth-child(even) {
            background: #f7fafb;
        }

        .pagina-jsp .tabla-jsp tbody tr:hover {
            background: #edf6f8;
        }

        .pagina-jsp .acciones-fila {
            display: flex;
            flex-wrap: wrap;
            gap: 6px;
            min-width: 170px;
        }

        .pagina-jsp .acciones-fila form {
            display: inline;
            margin: 0;
            padding: 0;
            border: 0;
            background: none;
            box-shadow: none;
        }

        .pagina-jsp .acciones-fila .boton-jsp {
            padding: 7px 10px;
            min-height: 34px;
            font-size: 12px;
        }

        .pagina-jsp .estado-jsp {
            display: inline-block;
            padding: 4px 9px;
            border-radius: 20px;
            font-weight: 700;
            font-size: 12px;
        }

        .pagina-jsp .estado-si {
            color: #196342;
            background: #e8f5ed;
        }

        .pagina-jsp .estado-no {
            color: #8b3740;
            background: #fbeef0;
        }

        .pagina-jsp .mensaje-jsp {
            padding: 14px 18px;
            margin-bottom: 16px;
            border: 1px solid #bedfd4;
            border-left: 4px solid #16816a;
            border-radius: 10px;
            background: #ecf8f2;
            color: #195841;
        }

        .pagina-jsp .mensaje-error-jsp {
            border-color: #edc4ca;
            border-left-color: #b22f46;
            background: #fff1f2;
            color: #902239;
        }

        .pagina-jsp .estado-vacio {
            padding: 26px;
            border: 1px dashed #bfd0d9;
            border-radius: 12px;
            background: #f7fafb;
            text-align: center;
        }

        @media (max-width: 700px) {
            .pagina-jsp .tarjeta-jsp {
                padding: 16px;
            }

            .pagina-jsp .barra-acciones {
                align-items: stretch;
            }
        }
    </style>
</head>

<body class="pagina-jsp">

<div class="marco-app">

    <!-- NAVEGACIÓN PRINCIPAL -->
    <header class="cabecera-app">
        <a href="${pageContext.request.contextPath}/viviendas-jpa.xhtml"
           class="marca-app">
            <span class="marca-simbolo">AU</span>
            <span class="marca-texto">
                <strong>AlquilaUDB</strong>
                <small>Viviendas para estudiantes</small>
            </span>
        </a>

        <nav class="navegacion-app" aria-label="Navegación principal">
            <a href="${pageContext.request.contextPath}/viviendas-jpa.xhtml">
                Catálogo JSF
            </a>
            <a href="${pageContext.request.contextPath}/cliente-rest.html">
                Cliente REST
            </a>
            <a href="${pageContext.request.contextPath}/vivienda"
               aria-current="page">
                Vista JSP
            </a>
        </nav>
    </header>

    <!-- PRESENTACIÓN -->
    <section class="hero-app">
        <span class="sobretitulo">FASE I · JSP Y SERVLETS</span>
        <h1>Viviendas para estudiantes</h1>
        <p>
            Consulta las opciones disponibles y conoce sus características.
            Las operaciones administrativas requieren el perfil ADMIN.
        </p>
    </section>

    <div class="barra-orientacion" role="note">
        <strong>¿Cómo funciona?</strong>
        Puedes consultar las viviendas libremente.
        Para agregar, editar o eliminar registros necesitas el perfil ADMIN.
    </div>

    <main class="contenido-jsp">

        <!-- MENSAJES DEL SERVLET -->
        <c:if test="${param.mensaje == 'creada'}">
            <div class="mensaje-jsp" role="status">
                <strong>La vivienda fue registrada correctamente.</strong>
            </div>
        </c:if>

        <c:if test="${param.mensaje == 'actualizada'}">
            <div class="mensaje-jsp" role="status">
                <strong>La vivienda fue actualizada correctamente.</strong>
            </div>
        </c:if>

        <c:if test="${param.mensaje == 'eliminada'}">
            <div class="mensaje-jsp" role="status">
                <strong>La vivienda fue eliminada correctamente.</strong>
            </div>
        </c:if>

        <c:if test="${param.mensaje == 'error'}">
            <div class="mensaje-jsp mensaje-error-jsp" role="alert">
                <strong>Ocurrió un error al realizar la operación.</strong>
                Comprueba los datos e inténtalo nuevamente.
            </div>
        </c:if>

        <!-- CATÁLOGO -->
        <section class="tarjeta-jsp">
            <div class="barra-acciones">
                <div>
                    <h2>Catálogo de viviendas</h2>
                    <p class="texto-ayuda">
                        Selecciona Ver detalle para consultar una vivienda.
                    </p>
                </div>

                <a class="boton-jsp"
                   href="${pageContext.request.contextPath}/formulario-vivienda.jsp">
                    + Agregar vivienda (ADMIN)
                </a>
            </div>

            <c:choose>
                <c:when test="${empty viviendas}">
                    <div class="estado-vacio" role="status">
                        <strong>No hay viviendas registradas.</strong>
                        <p>Cuando se agreguen viviendas aparecerán aquí.</p>
                    </div>
                </c:when>

                <c:otherwise>
                    <div class="tabla-scroll-jsp">
                        <table class="tabla-jsp">
                            <thead>
                                <tr>
                                    <th scope="col">ID</th>
                                    <th scope="col">Título</th>
                                    <th scope="col">Tipo</th>
                                    <th scope="col">Dirección</th>
                                    <th scope="col">Zona</th>
                                    <th scope="col">Precio</th>
                                    <th scope="col">Habitaciones</th>
                                    <th scope="col">Disponible</th>
                                    <th scope="col">Acciones</th>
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
                                                <c:when test="${vivienda.disponible}">
                                                    <span class="estado-jsp estado-si">
                                                        Sí
                                                    </span>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="estado-jsp estado-no">
                                                        No
                                                    </span>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>

                                        <td>
                                            <div class="acciones-fila">

                                                <!-- CONSULTA PÚBLICA -->
                                                <a class="boton-jsp"
                                                   href="${pageContext.request.contextPath}/vivienda?accion=detalle&amp;id=${vivienda.id}">
                                                    Ver detalle
                                                </a>

                                                <!-- EDICIÓN PROTEGIDA -->
                                                <a class="boton-jsp boton-secundario"
                                                   href="${pageContext.request.contextPath}/vivienda?accion=editar&amp;id=${vivienda.id}">
                                                    Editar
                                                </a>

                                                <!-- ELIMINACIÓN PROTEGIDA:
                                                     POST + TOKEN CSRF -->
                                                <form
                                                    action="${pageContext.request.contextPath}/vivienda"
                                                    method="post"
                                                    onsubmit="return confirm('¿Seguro que deseas eliminar definitivamente esta vivienda?');">

                                                    <input type="hidden"
                                                           name="accion"
                                                           value="eliminar">

                                                    <input type="hidden"
                                                           name="id"
                                                           value="${vivienda.id}">

                                                    <input type="hidden"
                                                           name="csrfToken"
                                                           value="<%= com.alquilaudb.seguridad.CsrfVivienda.obtenerToken(request) %>">

                                                    <button type="submit"
                                                            class="boton-jsp boton-peligro">
                                                        Eliminar
                                                    </button>
                                                </form>
                                            </div>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </c:otherwise>
            </c:choose>
        </section>

    </main>
</div>

</body>
</html>
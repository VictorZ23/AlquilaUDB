
<%--
    AlquilaUDB - Formulario JSP de registro y edición.
    Fase IV: token CSRF para las operaciones POST.
    Diseño visual final.
--%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>

<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <c:choose>
        <c:when test="${empty vivienda.id}">
            <title>Agregar vivienda - AlquilaUDB</title>
        </c:when>
        <c:otherwise>
            <title>Editar vivienda - AlquilaUDB</title>
        </c:otherwise>
    </c:choose>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/alquila-final.css">

    <style>
        body.pagina-formulario-jsp {
            margin: 0;
            background: #f2f6f9;
            color: #122e43;
            font: 16px/1.6 "Segoe UI", Arial, sans-serif;
        }

        .pagina-formulario-jsp .hero-app h1 {
            color: #fff !important;
        }

        .pagina-formulario-jsp .hero-app p {
            color: #e2f3f5;
        }

        .pagina-formulario-jsp .contenido-formulario-jsp {
            max-width: 850px;
            margin: 24px auto 45px;
        }

        .pagina-formulario-jsp .tarjeta-formulario-jsp {
            padding: clamp(20px, 4vw, 34px);
            background: #fff;
            border: 1px solid #dce7ed;
            border-radius: 16px;
            box-shadow: 0 14px 44px rgba(25,55,75,.075);
        }

        .pagina-formulario-jsp .tarjeta-formulario-jsp h2 {
            margin: 0 0 7px;
            color: #10354c;
            font-size: 24px;
        }

        .pagina-formulario-jsp .texto-ayuda {
            margin: 0 0 23px;
            color: #4b6474;
        }

        .pagina-formulario-jsp .grid-formulario-jsp {
            display: grid;
            grid-template-columns: repeat(2, minmax(0, 1fr));
            gap: 19px 20px;
        }

        .pagina-formulario-jsp .campo-jsp {
            min-width: 0;
        }

        .pagina-formulario-jsp .campo-ancho-jsp {
            grid-column: 1 / -1;
        }

        .pagina-formulario-jsp .etiqueta-jsp {
            display: block;
            margin-bottom: 7px;
            color: #29485a;
            font-size: 14px;
            font-weight: 700;
        }

        .pagina-formulario-jsp .entrada-jsp {
            box-sizing: border-box;
            display: block;
            width: 100%;
            min-height: 44px;
            padding: 10px 13px;
            background: #fff;
            color: #122e43;
            border: 1px solid #b8cbd5;
            border-radius: 10px;
            font: inherit;
        }

        .pagina-formulario-jsp textarea.entrada-jsp {
            min-height: 125px;
            resize: vertical;
        }

        .pagina-formulario-jsp .entrada-jsp:focus {
            outline: 3px solid rgba(18,132,139,.16);
            border-color: #12848b;
        }

        .pagina-formulario-jsp .opcion-jsp {
            display: flex;
            align-items: center;
            gap: 12px;
            padding: 13px;
            background: #f5fafb;
            border: 1px solid #dce7ed;
            border-radius: 10px;
            color: #29485a;
            font-weight: 700;
            cursor: pointer;
        }

        .pagina-formulario-jsp .opcion-jsp input {
            width: auto;
            min-height: auto;
            margin: 0;
            accent-color: #14617a;
        }

        .pagina-formulario-jsp .acciones-jsp {
            display: flex;
            flex-wrap: wrap;
            gap: 12px;
            align-items: center;
            margin-top: 26px;
        }

        .pagina-formulario-jsp .boton-jsp {
            display: inline-block;
            padding: 11px 19px;
            min-height: 44px;
            box-sizing: border-box;
            background: #14617a;
            border: 1px solid #0a455a;
            border-radius: 10px;
            color: #fff;
            font: inherit;
            font-size: 14px;
            font-weight: 700;
            text-decoration: none;
            cursor: pointer;
            text-align: center;
        }

        .pagina-formulario-jsp .boton-jsp:hover {
            background: #0a455a;
        }

        .pagina-formulario-jsp .boton-secundario {
            background: #f7fafb;
            color: #0a455a;
            border-color: #bfd0d9;
        }

        .pagina-formulario-jsp .boton-secundario:hover {
            background: #e7f1f5;
        }

        .pagina-formulario-jsp .mensaje-error-jsp {
            padding: 17px 20px;
            margin-bottom: 24px;
            background: #fff1f2;
            border: 1px solid #edc4ca;
            border-left: 4px solid #b22f46;
            border-radius: 10px;
            color: #902239;
        }

        .pagina-formulario-jsp .mensaje-error-jsp ul {
            margin-bottom: 0;
            padding-left: 20px;
        }

        .pagina-formulario-jsp .identificador-jsp {
            padding: 11px 15px;
            margin-bottom: 20px;
            border-radius: 10px;
            background: #eff6fa;
            color: #18465f;
        }

        @media (max-width: 700px) {
            .pagina-formulario-jsp .grid-formulario-jsp {
                grid-template-columns: 1fr;
            }

            .pagina-formulario-jsp .campo-ancho-jsp {
                grid-column: auto;
            }

            .pagina-formulario-jsp .tarjeta-formulario-jsp {
                padding: 18px 15px;
            }
        }
    </style>
</head>

<body class="pagina-formulario-jsp">

<div class="marco-app">

    <!-- ENCABEZADO -->
    <header class="cabecera-app">
        <a class="marca-app"
           href="${pageContext.request.contextPath}/viviendas-jpa.xhtml">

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

            <a href="${pageContext.request.contextPath}/vivienda">
                Vista JSP
            </a>
        </nav>
    </header>

    <!-- TÍTULO DINÁMICO -->
    <section class="hero-app">
        <span class="sobretitulo">
            GESTIÓN DE VIVIENDAS · ADMIN
        </span>

        <c:choose>
            <c:when test="${empty vivienda.id}">
                <h1>Agregar una vivienda</h1>
                <p>
                    Registra una nueva opción de alojamiento
                    para los estudiantes universitarios.
                </p>
            </c:when>

            <c:otherwise>
                <h1>Editar una vivienda</h1>
                <p>
                    Actualiza los datos de una vivienda
                    registrada en el catálogo.
                </p>
            </c:otherwise>
        </c:choose>
    </section>

    <div class="barra-orientacion" role="note">
        <strong>¿Cómo funciona?</strong>
        Esta operación requiere el perfil ADMIN.
        Completa los campos, comprueba la información
        y guarda los cambios.
    </div>

    <main class="contenido-formulario-jsp">

        <section class="tarjeta-formulario-jsp">

            <c:choose>
                <c:when test="${empty vivienda.id}">
                    <h2>Información de la nueva vivienda</h2>
                </c:when>

                <c:otherwise>
                    <h2>Información para actualizar</h2>
                </c:otherwise>
            </c:choose>

            <p class="texto-ayuda">
                Introduce la información de la vivienda.
                Los campos obligatorios deben completarse
                antes de guardar.
            </p>

            <!-- IDENTIFICADOR SOLO EN EDICIÓN -->
            <c:if test="${not empty vivienda.id}">
                <div class="identificador-jsp">
                    <strong>ID de vivienda:</strong>
                    <c:out value="${vivienda.id}"/>
                </div>
            </c:if>

            <!-- ERRORES DE VALIDACIÓN DEL SERVIDOR -->
            <c:if test="${not empty errores}">
                <div class="mensaje-error-jsp" role="alert">
                    <strong>No se pudo guardar la vivienda:</strong>

                    <ul>
                        <c:forEach var="error" items="${errores}">
                            <li><c:out value="${error}"/></li>
                        </c:forEach>
                    </ul>
                </div>
            </c:if>

            <!-- FORMULARIO PROTEGIDO -->
            <form
                action="${pageContext.request.contextPath}/vivienda"
                method="post">

                <!-- TOKEN CSRF: NO ELIMINAR -->
                <input type="hidden"
                       name="csrfToken"
                       value="<%= com.alquilaudb.seguridad.CsrfVivienda.obtenerToken(request) %>">

                <input type="hidden"
                       name="id"
                       value="${vivienda.id}">

                <div class="grid-formulario-jsp">

                    <!-- TÍTULO -->
                    <div class="campo-jsp">
                        <label class="etiqueta-jsp" for="titulo">
                            Título de la vivienda
                        </label>

                        <input class="entrada-jsp"
                               type="text"
                               id="titulo"
                               name="titulo"
                               value="${fn:escapeXml(vivienda.titulo)}"
                               required>
                    </div>

                    <!-- TIPO -->
                    <div class="campo-jsp">
                        <label class="etiqueta-jsp" for="tipo">
                            Tipo de vivienda
                        </label>

                        <select class="entrada-jsp"
                                id="tipo"
                                name="tipo"
                                required>
                            <option value="">
                                Selecciona una opción
                            </option>

                            <option value="Casa"
                                ${vivienda.tipo == 'Casa' ? 'selected' : ''}>
                                Casa
                            </option>

                            <option value="Apartamento"
                                ${vivienda.tipo == 'Apartamento' ? 'selected' : ''}>
                                Apartamento
                            </option>

                            <option value="Habitación"
                                ${vivienda.tipo == 'Habitación' ? 'selected' : ''}>
                                Habitación
                            </option>
                        </select>
                    </div>

                    <!-- DIRECCIÓN -->
                    <div class="campo-jsp campo-ancho-jsp">
                        <label class="etiqueta-jsp" for="direccion">
                            Dirección
                        </label>

                        <input class="entrada-jsp"
                               type="text"
                               id="direccion"
                               name="direccion"
                               value="${fn:escapeXml(vivienda.direccion)}"
                               required>
                    </div>

                    <!-- ZONA -->
                    <div class="campo-jsp">
                        <label class="etiqueta-jsp" for="zona">
                            Zona
                        </label>

                        <input class="entrada-jsp"
                               type="text"
                               id="zona"
                               name="zona"
                               value="${fn:escapeXml(vivienda.zona)}"
                               required>
                    </div>

                    <!-- PRECIO -->
                    <div class="campo-jsp">
                        <label class="etiqueta-jsp" for="precio">
                            Precio mensual ($)
                        </label>

                        <input class="entrada-jsp"
                               type="number"
                               id="precio"
                               name="precio"
                               step="0.01"
                               min="0.01"
                               value="${fn:escapeXml(vivienda.precio)}"
                               required>
                    </div>

                    <!-- HABITACIONES -->
                    <div class="campo-jsp">
                        <label class="etiqueta-jsp" for="habitaciones">
                            Número de habitaciones
                        </label>

                        <input class="entrada-jsp"
                               type="number"
                               id="habitaciones"
                               name="habitaciones"
                               min="1"
                               value="${fn:escapeXml(vivienda.habitaciones)}"
                               required>
                    </div>

                    <!-- DESCRIPCIÓN -->
                    <div class="campo-jsp campo-ancho-jsp">
                        <label class="etiqueta-jsp" for="descripcion">
                            Descripción
                        </label>

                        <textarea class="entrada-jsp"
                                  id="descripcion"
                                  name="descripcion"
                                  rows="5"><c:out value="${vivienda.descripcion}"/></textarea>
                    </div>

                    <!-- DISPONIBILIDAD -->
                    <div class="campo-jsp campo-ancho-jsp">
                        <label class="opcion-jsp">
                            <input type="checkbox"
                                   name="disponible"
                                   ${empty vivienda.id || vivienda.disponible ? 'checked' : ''}>

                            Vivienda disponible
                        </label>
                    </div>

                </div>

                <!-- ACCIONES -->
                <div class="acciones-jsp">
                    <c:choose>
                        <c:when test="${empty vivienda.id}">
                            <button class="boton-jsp" type="submit">
                                Guardar vivienda
                            </button>
                        </c:when>

                        <c:otherwise>
                            <button class="boton-jsp" type="submit">
                                Guardar cambios
                            </button>
                        </c:otherwise>
                    </c:choose>

                    <a class="boton-jsp boton-secundario"
                       href="${pageContext.request.contextPath}/vivienda">
                        Cancelar y volver al catálogo
                    </a>
                </div>

            </form>

        </section>

    </main>
</div>

</body>
</html>
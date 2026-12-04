<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Tomas de hoy — MediRecord</title>
    <link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&display=swap">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilos.css">
</head>
<body>
<div class="app">

    <jsp:include page="/WEB-INF/jspf/menu.jsp">
        <jsp:param name="activo" value="hoy" />
    </jsp:include>

    <main class="contenido">

        <header class="encabezado">
            <h1>Tomas de hoy</h1>
            <p>Marca cada toma cuando la hagas, o márcala como omitida.</p>
        </header>

        <c:if test="${not empty sessionScope.mensaje}">
            <div class="mensaje mensaje-ok" role="status"><c:out value="${sessionScope.mensaje}" /></div>
            <c:remove var="mensaje" scope="session" />
        </c:if>
        <c:if test="${not empty sessionScope.error}">
            <div class="mensaje mensaje-error" role="alert"><c:out value="${sessionScope.error}" /></div>
            <c:remove var="error" scope="session" />
        </c:if>

        <section class="tarjeta" aria-labelledby="titulo-tomas">
            <div class="tarjeta-cab">
                <h2 id="titulo-tomas">Tomas programadas (<c:out value="${empty tomas ? 0 : tomas.size()}" />)</h2>
            </div>
            <div class="tabla-scroll">
                <table>
                    <thead>
                        <tr>
                            <th>Hora programada</th>
                            <th>Tratamiento</th>
                            <th>Hora real</th>
                            <th>Estado</th>
                            <th><span style="position:absolute;width:1px;height:1px;overflow:hidden;">Acciones</span></th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="toma" items="${tomas}">
                            <tr>
                                <td><strong><fmt:formatDate value="${toma.fechaHoraProgramada}" pattern="HH:mm" /></strong></td>
                                <td>Tratamiento #<c:out value="${toma.tratamientoId}" /></td>
                                <td>
                                    <c:choose>
                                        <c:when test="${not empty toma.fechaHoraReal}">
                                            <fmt:formatDate value="${toma.fechaHoraReal}" pattern="HH:mm" />
                                        </c:when>
                                        <c:otherwise>—</c:otherwise>
                                    </c:choose>
                                </td>
                                <td>
                                    <c:choose>
                                        <c:when test="${toma.estado == 'TOMADA'}"><span class="badge badge-ok">Tomada</span></c:when>
                                        <c:when test="${toma.estado == 'OMITIDA'}"><span class="badge badge-peligro">Omitida</span></c:when>
                                        <c:otherwise><span class="badge badge-aviso">Pendiente</span></c:otherwise>
                                    </c:choose>
                                </td>
                                <td>
                                    <c:if test="${toma.estado == 'PENDIENTE'}">
                                        <span class="acciones">
                                            <form action="${pageContext.request.contextPath}/tomas" method="post">
                                                <input type="hidden" name="id" value="${toma.id}" />
                                                <input type="hidden" name="accion" value="tomar" />
                                                <button type="submit" class="btn btn-p">Tomar</button>
                                            </form>
                                            <form action="${pageContext.request.contextPath}/tomas" method="post">
                                                <input type="hidden" name="id" value="${toma.id}" />
                                                <input type="hidden" name="accion" value="omitir" />
                                                <button type="submit" class="btn btn-s">Omitir</button>
                                            </form>
                                        </span>
                                    </c:if>
                                </td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty tomas}">
                            <tr><td colspan="5" class="vacio">No tienes tomas programadas para hoy.</td></tr>
                        </c:if>
                    </tbody>
                </table>
            </div>
        </section>

    </main>
</div>
</body>
</html>
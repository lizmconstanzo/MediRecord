<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Historial de tomas — MediRecord</title>
    <link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&display=swap">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilos.css">
</head>
<body>
<div class="app">

    <jsp:include page="/WEB-INF/jspf/menu.jsp">
        <jsp:param name="activo" value="historial" />
    </jsp:include>

    <main class="contenido">

        <header class="encabezado">
            <h1>Historial de tomas</h1>
            <p>Revisa qué tomaste, qué omitiste y qué sigue pendiente.</p>
        </header>

        <section class="tarjeta tarjeta-filtros" aria-label="Filtros del historial">
            <form action="${pageContext.request.contextPath}/tomas" method="get" class="filtros-form">
                <input type="hidden" name="vista" value="historial" />

                <div class="campo">
                    <label for="estado">Estado</label>
                    <select id="estado" name="estado">
                        <option value="">Todos</option>
                        <option value="TOMADA" ${filtroEstado == 'TOMADA' ? 'selected' : ''}>Tomada</option>
                        <option value="OMITIDA" ${filtroEstado == 'OMITIDA' ? 'selected' : ''}>Omitida</option>
                        <option value="PENDIENTE" ${filtroEstado == 'PENDIENTE' ? 'selected' : ''}>Pendiente</option>
                    </select>
                </div>

                <div class="campo">
                    <label for="desde">Desde</label>
                    <input type="date" id="desde" name="desde" value="<c:out value='${filtroDesde}' />" />
                </div>

                <div class="campo">
                    <label for="hasta">Hasta</label>
                    <input type="date" id="hasta" name="hasta" value="<c:out value='${filtroHasta}' />" />
                </div>

                <div class="filtros-botones">
                    <button type="submit" class="btn btn-p">Filtrar</button>
                    <a href="${pageContext.request.contextPath}/tomas?vista=historial" class="btn btn-s">Limpiar</a>
                </div>
            </form>
        </section>

        <section class="tarjeta" aria-labelledby="titulo-historial">
            <div class="tarjeta-cab">
                <h2 id="titulo-historial">Registro (<c:out value="${empty tomas ? 0 : tomas.size()}" />)</h2>
            </div>
            <div class="tabla-scroll">
                <table>
                    <thead>
                        <tr>
                            <th>Fecha y hora programada</th>
                            <th>Tratamiento</th>
                            <th>Fecha y hora real</th>
                            <th>Estado</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="toma" items="${tomas}">
                            <tr>
                                <td><strong><fmt:formatDate value="${toma.fechaHoraProgramada}" pattern="dd/MM/yyyy HH:mm" /></strong></td>
                                <td>Tratamiento #<c:out value="${toma.tratamientoId}" /></td>
                                <td>
                                    <c:choose>
                                        <c:when test="${not empty toma.fechaHoraReal}">
                                            <fmt:formatDate value="${toma.fechaHoraReal}" pattern="dd/MM/yyyy HH:mm" />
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
                            </tr>
                        </c:forEach>
                        <c:if test="${empty tomas}">
                            <tr><td colspan="4" class="vacio">No hay registros de tomas para mostrar.</td></tr>
                        </c:if>
                    </tbody>
                </table>
            </div>
        </section>

    </main>
</div>
</body>
</html>
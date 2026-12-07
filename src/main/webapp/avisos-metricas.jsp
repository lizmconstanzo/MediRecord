<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>MediRecord — Avisos y Métricas</title>
    <link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&display=swap">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilos.css">
</head>
<body>
<div class="app">

    <jsp:include page="/WEB-INF/jspf/menu.jsp">
        <jsp:param name="activo" value="avisos-metricas" />
    </jsp:include>

    <main class="contenido">

        <header class="encabezado">
            <h1>Avisos y Métricas</h1>
            <p>Revisa tu cumplimiento de tomas y alertas de inventario.</p>
        </header>

        <c:if test="${not empty mensajeExito}">
            <div class="mensaje mensaje-ok" role="status"><c:out value="${mensajeExito}" /></div>
        </c:if>
        <c:if test="${not empty mensajeError}">
            <div class="mensaje mensaje-error" role="alert"><c:out value="${mensajeError}" /></div>
        </c:if>

        <section class="tarjeta" aria-labelledby="titulo-filtro" style="margin-bottom: 1.25rem;">
            <form class="tarjeta-cuerpo" method="get" action="${pageContext.request.contextPath}/avisos-metricas">
                <h2 id="titulo-filtro">Filtrar por rango de fechas</h2>

                <div class="fila">
                    <div class="campo">
                        <label for="desde">Desde</label>
                        <input type="date" id="desde" name="desde" value="<c:out value='${desde}' />">
                    </div>
                    <div class="campo">
                        <label for="hasta">Hasta</label>
                        <input type="date" id="hasta" name="hasta" value="<c:out value='${hasta}' />">
                    </div>
                </div>

                <div class="form-acciones">
                    <button type="submit" class="btn btn-p">Filtrar</button>
                    <a class="btn btn-s" href="${pageContext.request.contextPath}/avisos-metricas">Limpiar</a>
                </div>
            </form>
        </section>

        <div class="columnas">

            <section class="tarjeta" aria-labelledby="titulo-cumplimiento">
                <div class="tarjeta-cab">
                    <h2 id="titulo-cumplimiento">Cumplimiento de Tomas</h2>
                </div>
                <div class="tarjeta-cuerpo">
                    <c:choose>
                        <c:when test="${not empty resumenMetricas}">
                            <ul>
                                <li><strong>Porcentaje de cumplimiento:</strong> <c:out value="${resumenMetricas.porcentajeCumplimiento}" />%</li>
                                <li><strong>Total de tomas:</strong> <c:out value="${resumenMetricas.totalTomas}" /></li>
                                <li><strong>Realizadas (TOMADA):</strong> <c:out value="${resumenMetricas.tomasRealizadas}" /></li>
                                <li><strong>Omitidas (OMITIDA):</strong> <c:out value="${resumenMetricas.tomasOmitidas}" /></li>
                                <li><strong>Pendientes (PENDIENTE):</strong> <c:out value="${resumenMetricas.tomasPendientes}" /></li>
                            </ul>
                        </c:when>
                        <c:otherwise>
                            <p class="vacio">No hay métricas disponibles para el rango seleccionado.</p>
                        </c:otherwise>
                    </c:choose>
                </div>
            </section>

            <section class="tarjeta" aria-labelledby="titulo-stock">
                <div class="tarjeta-cab">
                    <h2 id="titulo-stock">Alertas de Stock Bajo</h2>
                </div>
                <div class="tarjeta-cuerpo">
                    <c:choose>
                        <c:when test="${not empty alertasStockBajo}">
                            <ul>
                                <c:forEach var="alerta" items="${alertasStockBajo}">
                                    <li>
                                        <strong><c:out value="${alerta.nombre}" /></strong>
                                        (<c:out value="${alerta.stockActual}" /> disponibles) — <c:out value="${alerta.mensaje}" />
                                    </li>
                                </c:forEach>
                            </ul>
                        </c:when>
                        <c:otherwise>
                            <p class="vacio">No hay medicamentos con stock bajo.</p>
                        </c:otherwise>
                    </c:choose>
                </div>
            </section>

        </div>

        <section class="tarjeta" aria-labelledby="titulo-vencimiento" style="margin-top: 1.25rem;">
            <div class="tarjeta-cab">
                <h2 id="titulo-vencimiento">Alertas de Vencimiento</h2>
            </div>
            <div class="tarjeta-cuerpo">
                <c:choose>
                    <c:when test="${not empty alertasVencimiento}">
                        <ul>
                            <c:forEach var="alerta" items="${alertasVencimiento}">
                                <li>
                                    <strong><c:out value="${alerta.nombre}" /></strong>
                                    [<c:out value="${alerta.tipo}" />] — <c:out value="${alerta.mensaje}" />
                                </li>
                            </c:forEach>
                        </ul>
                    </c:when>
                    <c:otherwise>
                        <p class="vacio">No hay medicamentos próximos a vencer o vencidos.</p>
                    </c:otherwise>
                </c:choose>
            </div>
        </section>

    </main>
</div>
</body>
</html>
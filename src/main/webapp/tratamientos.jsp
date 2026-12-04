<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>Tratamientos — MediRecord</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilos.css">
</head>
<body>
    <div class="layout">
        <jsp:include page="/WEB-INF/jspf/menu.jsp">
    <jsp:param name="activo" value="tratamientos" />
</jsp:include>

        <main class="contenido">
            <div class="encabezado-pagina">
                <div>
                    <h1>Tratamientos</h1>
                    <p class="subtitulo">Configura horarios, frecuencias y vigencias de tus medicamentos.</p>
                </div>
                <a href="${pageContext.request.contextPath}/tratamientos?accion=nuevo" class="btn btn-p">
                    + Nuevo tratamiento
                </a>
            </div>

            <c:if test="${not empty mensajeExito}">
                <div class="alerta alerta-exito"><c:out value="${mensajeExito}" /></div>
            </c:if>
            <c:if test="${not empty mensajeError}">
                <div class="alerta alerta-error"><c:out value="${mensajeError}" /></div>
            </c:if>

            <section class="tarjeta">
                <c:choose>
                    <c:when test="${empty tratamientos}">
                        <p class="vacio">Aún no tienes tratamientos registrados.</p>
                    </c:when>
                    <c:otherwise>
                        <div class="tabla-scroll">
                            <table class="tabla">
                                <thead>
                                    <tr>
                                        <th>Medicamento</th>
                                        <th>Frecuencia</th>
                                        <th>Hora inicio</th>
                                        <th>Fecha inicio</th>
                                        <th>Fecha fin</th>
                                        <th>Estado</th>
                                        <th>Acciones</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach var="t" items="${tratamientos}">
                                        <c:set var="nombreMed" value="Medicamento #${t.medicamentoId}" />
                                        <c:forEach var="m" items="${medicamentos}">
                                            <c:if test="${m.id == t.medicamentoId}">
                                                <c:set var="nombreMed" value="${m.nombre}" />
                                            </c:if>
                                        </c:forEach>
                                        <tr>
                                            <td><strong><c:out value="${nombreMed}" /></strong></td>
                                            <td>Cada <c:out value="${t.frecuenciaHoras}" /> h</td>
                                            <td><c:out value="${t.horaInicio}" /></td>
                                            <td><c:out value="${t.fechaInicio}" /></td>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${not empty t.fechaFin}">
                                                        <c:out value="${t.fechaFin}" />
                                                    </c:when>
                                                    <c:otherwise>Sin fecha fin</c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${t.activo}">
                                                        <span class="badge badge-ok">Activo</span>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <span class="badge badge-pausado">Pausado</span>
                                                    </c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td class="acciones">
                                                <a href="${pageContext.request.contextPath}/tratamientos?accion=editar&id=${t.id}"
                                                   class="btn btn-s">Editar</a>

                                                <form action="${pageContext.request.contextPath}/tratamientos" method="post" class="inline-form">
                                                    <input type="hidden" name="accion" value="toggle">
                                                    <input type="hidden" name="id" value="${t.id}">
                                                    <input type="hidden" name="activo" value="${not t.activo}">
                                                    <button type="submit" class="btn btn-s">
                                                        <c:out value="${t.activo ? 'Pausar' : 'Activar'}" />
                                                    </button>
                                                </form>

                                                <form action="${pageContext.request.contextPath}/tratamientos" method="post"
                                                      class="inline-form"
                                                      onsubmit="return confirm('¿Eliminar este tratamiento?');">
                                                    <input type="hidden" name="accion" value="eliminar">
                                                    <input type="hidden" name="id" value="${t.id}">
                                                    <button type="submit" class="btn btn-peligro">Eliminar</button>
                                                </form>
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
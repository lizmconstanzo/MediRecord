<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="hoy" value="<%= java.time.LocalDate.now() %>" />
<c:set var="limite" value="<%= java.time.LocalDate.now().plusDays(30) %>" />
<c:set var="formatoFecha" value='<%= java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy") %>' />
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>MediRecord — Medicamentos</title>
    <link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&display=swap">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilos.css">
</head>
<body>
<div class="app">

    <jsp:include page="/WEB-INF/jspf/menu.jsp">
        <jsp:param name="activo" value="medicamentos" />
    </jsp:include>

    <main class="contenido">

        <header class="encabezado">
            <h1>Medicamentos</h1>
            <p>Registra lo que tomas y controla tu stock.</p>
        </header>

        <c:if test="${not empty mensajeExito}">
            <div class="mensaje mensaje-ok" role="status"><c:out value="${mensajeExito}" /></div>
        </c:if>
        <c:if test="${not empty mensajeError}">
            <div class="mensaje mensaje-error" role="alert"><c:out value="${mensajeError}" /></div>
        </c:if>

        <div class="columnas">

            <%-- ===== Listado ===== --%>
            <section class="tarjeta col-tabla" aria-labelledby="titulo-lista">
                <div class="tarjeta-cab">
                    <h2 id="titulo-lista">Mis medicamentos (<c:out value="${listaMedicamentos.size()}" />)</h2>
                </div>
                <div class="tabla-scroll">
                    <table>
                        <thead>
                            <tr>
                                <th>Nombre</th>
                                <th>Dosis</th>
                                <th>Presentación</th>
                                <th>Stock</th>
                                <th>Vence</th>
                                <th><span style="position:absolute;width:1px;height:1px;overflow:hidden;">Acciones</span></th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="med" items="${listaMedicamentos}">
                                <tr>
                                    <td><strong><c:out value="${med.nombre}" /></strong></td>
                                    <td><c:out value="${med.dosis}" /></td>
                                    <td><c:out value="${med.presentacion}" /></td>
                                    <td>
                                        <span class="stock">
                                            <c:out value="${med.stockActual}" />
                                            <c:if test="${med.stockActual <= 7}">
                                                <span class="badge badge-aviso">Stock bajo</span>
                                            </c:if>
                                        </span>
                                    </td>
                                    <td>
                                        <span class="stock">
                                            <c:if test="${not empty med.fechaVencimiento}">
                                                <c:out value="${med.fechaVencimiento.format(formatoFecha)}" />
                                                <c:choose>
                                                    <c:when test="${med.fechaVencimiento.isBefore(hoy)}">
                                                        <span class="badge badge-peligro">Vencido</span>
                                                    </c:when>
                                                    <c:when test="${med.fechaVencimiento.isBefore(limite)}">
                                                        <span class="badge badge-peligro">Por vencer</span>
                                                    </c:when>
                                                </c:choose>
                                            </c:if>
                                        </span>
                                    </td>
                                    <td>
                                        <span class="acciones">
                                            <a class="btn btn-s"
                                               href="${pageContext.request.contextPath}/medicamentos?accion=editar&id=${med.id}">Editar</a>
                                            <form action="${pageContext.request.contextPath}/medicamentos" method="post">
                                                <input type="hidden" name="accion" value="eliminar" />
                                                <input type="hidden" name="id" value="${med.id}" />
                                                <button type="submit" class="btn btn-d"
                                                        onclick="return confirm('¿Eliminar este medicamento?');">Eliminar</button>
                                            </form>
                                        </span>
                                    </td>
                                </tr>
                            </c:forEach>
                            <c:if test="${empty listaMedicamentos}">
                                <tr><td colspan="6" class="vacio">No hay medicamentos registrados todavía.</td></tr>
                            </c:if>
                        </tbody>
                    </table>
                </div>
            </section>

            <%-- ===== Formulario (crear / editar) ===== --%>
            <section class="tarjeta col-form" aria-labelledby="titulo-form">
                <form class="tarjeta-cuerpo" action="${pageContext.request.contextPath}/medicamentos" method="post">
                    <h2 id="titulo-form">
                        <c:choose>
                            <c:when test="${not empty medicamentoEditar}">Editar medicamento</c:when>
                            <c:otherwise>Nuevo medicamento</c:otherwise>
                        </c:choose>
                    </h2>

                    <c:choose>
                        <c:when test="${not empty medicamentoEditar}">
                            <input type="hidden" name="accion" value="actualizar" />
                            <input type="hidden" name="id" value="${medicamentoEditar.id}" />
                        </c:when>
                        <c:otherwise>
                            <input type="hidden" name="accion" value="crear" />
                        </c:otherwise>
                    </c:choose>

                    <div class="campo">
                        <label for="nombre">Nombre*</label>
                        <input type="text" id="nombre" name="nombre" required maxlength="120"
                               placeholder="Ej. Ibuprofeno"
                               value="<c:out value='${medicamentoEditar.nombre}' />" />
                    </div>

                    <div class="fila">
                        <div class="campo">
                            <label for="dosis">Dosis</label>
                            <input type="text" id="dosis" name="dosis" maxlength="80"
                                   placeholder="400 mg"
                                   value="<c:out value='${medicamentoEditar.dosis}' />" />
                        </div>
                        <div class="campo">
                            <label for="presentacion">Presentación</label>
                            <input type="text" id="presentacion" name="presentacion" maxlength="80"
                                   placeholder="Tabletas"
                                   value="<c:out value='${medicamentoEditar.presentacion}' />" />
                        </div>
                    </div>

                    <div class="fila">
                        <div class="campo">
                            <label for="stockActual">Stock actual*</label>
                            <input type="number" id="stockActual" name="stockActual" min="0" required
                                   value="${not empty medicamentoEditar ? medicamentoEditar.stockActual : 0}" />
                        </div>
                        <div class="campo">
                            <label for="fechaVencimiento">Vencimiento*</label>
                            <input type="date" id="fechaVencimiento" name="fechaVencimiento" required
                                   value="${medicamentoEditar.fechaVencimiento}" />
                        </div>
                    </div>

                    <div class="form-acciones">
                        <button type="submit" class="btn btn-p">
                            <c:choose>
                                <c:when test="${not empty medicamentoEditar}">Guardar cambios</c:when>
                                <c:otherwise>Guardar medicamento</c:otherwise>
                            </c:choose>
                        </button>
                        <c:if test="${not empty medicamentoEditar}">
                            <a class="btn btn-s" href="${pageContext.request.contextPath}/medicamentos">Cancelar</a>
                        </c:if>
                    </div>
                </form>
            </section>

        </div>
    </main>
</div>
</body>
</html>
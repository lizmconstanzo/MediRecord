<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>MediRecord — Medicamentos</title>
</head>
<body>
    <h1>Medicamentos</h1>

<form action="${pageContext.request.contextPath}/logout" method="post">
    <button type="submit">Cerrar sesión</button>
</form>

    <c:if test="${not empty mensajeExito}">
        <p><strong>Éxito:</strong> <c:out value="${mensajeExito}" /></p>
    </c:if>

    <c:if test="${not empty mensajeError}">
        <p><strong>Error:</strong> <c:out value="${mensajeError}" /></p>
    </c:if>

    <h2>
        <c:choose>
            <c:when test="${not empty medicamentoEditar}">Editar medicamento</c:when>
            <c:otherwise>Nuevo medicamento</c:otherwise>
        </c:choose>
    </h2>

    <form action="${pageContext.request.contextPath}/medicamentos" method="post">
        <c:choose>
            <c:when test="${not empty medicamentoEditar}">
                <input type="hidden" name="accion" value="actualizar" />
                <input type="hidden" name="id" value="${medicamentoEditar.id}" />
            </c:when>
            <c:otherwise>
                <input type="hidden" name="accion" value="crear" />
            </c:otherwise>
        </c:choose>

        <div>
            <label for="nombre">Nombre*:</label>
            <input type="text" id="nombre" name="nombre" required maxlength="120"
                   value="<c:out value='${medicamentoEditar.nombre}' />" />
        </div>
        <div>
            <label for="dosis">Dosis:</label>
            <input type="text" id="dosis" name="dosis" maxlength="80"
                   value="<c:out value='${medicamentoEditar.dosis}' />" />
        </div>
        <div>
            <label for="presentacion">Presentación:</label>
            <input type="text" id="presentacion" name="presentacion" maxlength="80"
                   value="<c:out value='${medicamentoEditar.presentacion}' />" />
        </div>
        <div>
            <label for="stockActual">Stock actual*:</label>
            <input type="number" id="stockActual" name="stockActual" min="0" required
                   value="${not empty medicamentoEditar ? medicamentoEditar.stockActual : 0}" />
        </div>
        <div>
            <label for="fechaVencimiento">Fecha de vencimiento*:</label>
            <input type="date" id="fechaVencimiento" name="fechaVencimiento" required
                   value="${medicamentoEditar.fechaVencimiento}" />
        </div>

        <button type="submit">
            <c:choose>
                <c:when test="${not empty medicamentoEditar}">Guardar cambios</c:when>
                <c:otherwise>Guardar medicamento</c:otherwise>
            </c:choose>
        </button>

        <c:if test="${not empty medicamentoEditar}">
            <a href="${pageContext.request.contextPath}/medicamentos">Cancelar</a>
        </c:if>
    </form>

    <h2>Listado de medicamentos</h2>

    <table border="1" style="border-collapse: collapse;">
        <thead>
            <tr>
               <th style="padding: 6px;">Nombre</th>
                <th style="padding: 6px;">Dosis</th>
                <th style="padding: 6px;">Presentación</th>
                <th style="padding: 6px;">Stock</th>
                <th style="padding: 6px;">Vencimiento</th>
                <th style="padding: 6px;">Acciones</th>
            </tr>
        </thead>
        <tbody>
            <c:forEach var="med" items="${listaMedicamentos}">
                <tr>
                    <td style="padding: 6px;"><c:out value="${med.nombre}" /></td>
                    <td style="padding: 6px;"><c:out value="${med.dosis}" /></td>
                    <td style="padding: 6px;"><c:out value="${med.presentacion}" /></td>
                    <td style="padding: 6px;"><c:out value="${med.stockActual}" /></td>
                    <td style="padding: 6px;"><c:out value="${med.fechaVencimiento}" /></td>
                    <td style="padding: 6px;">
                        <a href="${pageContext.request.contextPath}/medicamentos?accion=editar&id=${med.id}">Editar</a>
                        <form action="${pageContext.request.contextPath}/medicamentos" method="post" style="display:inline;">
                            <input type="hidden" name="accion" value="eliminar" />
                            <input type="hidden" name="id" value="${med.id}" />
                            <button type="submit" onclick="return confirm('¿Eliminar este medicamento?');">Eliminar</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty listaMedicamentos}">
                <tr>
                    <td colspan="6">No hay medicamentos registrados todavía.</td>
                </tr>
            </c:if>
        </tbody>
    </table>
</body>
</html>
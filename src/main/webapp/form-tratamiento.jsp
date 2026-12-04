<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title><c:out value="${esEdicion ? 'Editar tratamiento' : 'Nuevo tratamiento'}" /> — MediRecord</title>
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
                    <h1><c:out value="${esEdicion ? 'Editar tratamiento' : 'Nuevo tratamiento'}" /></h1>
                    <p class="subtitulo">Al guardar un tratamiento activo se generan sus tomas programadas.</p>
                </div>
                <a href="${pageContext.request.contextPath}/tratamientos" class="btn btn-s">Volver</a>
            </div>

            <c:if test="${not empty mensajeError}">
                <div class="alerta alerta-error"><c:out value="${mensajeError}" /></div>
            </c:if>

            <section class="tarjeta">
                <form action="${pageContext.request.contextPath}/tratamientos" method="post" class="formulario">
                    <input type="hidden" name="accion" value="guardar">
                    <c:if test="${esEdicion}">
                        <input type="hidden" name="id" value="${tratamiento.id}">
                    </c:if>

                    <div class="campo">
                        <label for="medicamentoId">Medicamento</label>
                        <select id="medicamentoId" name="medicamentoId" required>
                            <option value="">Selecciona un medicamento</option>
                            <c:forEach var="m" items="${medicamentos}">
                                <option value="${m.id}" ${m.id == tratamiento.medicamentoId ? 'selected' : ''}>
                                    <c:out value="${m.nombre}" />
                                    <c:if test="${not empty m.dosis}"> (<c:out value="${m.dosis}" />)</c:if>
                                </option>
                            </c:forEach>
                        </select>
                    </div>

                    <div class="fila-campos">
                        <div class="campo">
                            <label for="frecuenciaHoras">Frecuencia (horas, 1 a 24)</label>
                            <input type="number" id="frecuenciaHoras" name="frecuenciaHoras"
                                   min="1" max="24" required
                                   value="${tratamiento.frecuenciaHoras > 0 ? tratamiento.frecuenciaHoras : 8}">
                        </div>

                        <div class="campo">
                            <label for="horaInicio">Hora de inicio</label>
                            <input type="time" id="horaInicio" name="horaInicio" required
                                   value="${tratamiento.horaInicio}">
                        </div>
                    </div>

                    <div class="fila-campos">
                        <div class="campo">
                            <label for="fechaInicio">Fecha de inicio</label>
                            <input type="date" id="fechaInicio" name="fechaInicio" required
                                   value="${tratamiento.fechaInicio}">
                        </div>

                        <div class="campo">
                            <label for="fechaFin">Fecha de fin (opcional)</label>
                            <input type="date" id="fechaFin" name="fechaFin"
                                   value="${tratamiento.fechaFin}">
                        </div>
                    </div>

                    <div class="campo-check">
                        <label>
                            <input type="checkbox" name="activo" value="true" ${tratamiento.activo ? 'checked' : ''}>
                            Tratamiento activo
                        </label>
                    </div>

                    <div class="acciones-form">
                        <button type="submit" class="btn btn-p">
                            <c:out value="${esEdicion ? 'Guardar cambios' : 'Registrar tratamiento'}" />
                        </button>
                        <a href="${pageContext.request.contextPath}/tratamientos" class="btn btn-s">Cancelar</a>
                    </div>
                </form>
            </section>
        </main>
    </div>
</body>
</html>
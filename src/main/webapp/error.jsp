<%@ page isErrorPage="true" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Error — MediRecord</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilos.css">
</head>
<body>
<div class="auth">
    <section class="auth-form">
        <div class="tarjeta auth-tarjeta">
            <c:choose>
                <c:when test="${pageContext.errorData.statusCode == 404}">
                    <h2>Página no encontrada</h2>
                    <p class="suave">La dirección que buscas no existe o fue movida.</p>
                </c:when>
                <c:otherwise>
                    <h2>Ocurrió un problema</h2>
                    <p class="suave">No pudimos completar la operación. Inténtalo de nuevo en unos momentos.</p>
                </c:otherwise>
            </c:choose>
            <a class="btn btn-p" href="${pageContext.request.contextPath}/medicamentos">Volver al inicio</a>
        </div>
    </section>
</div>
</body>
</html>

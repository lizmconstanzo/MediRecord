
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Registro - MediRecord</title>
</head>
<body>

    <h1>Crear cuenta en MediRecord</h1>

    <c:if test="${not empty error}"><p><c:out value="${error}" /></p></c:if>

    <form action="${pageContext.request.contextPath}/registro" method="post">

        <label>Nombre:</label>
        <input type="text" name="nombre" required>

        <br><br>

        <label>Correo:</label>
        <input type="email" name="correo" required>

        <br><br>

        <label>Contraseña:</label>
        <input type="password" name="password" required minlength="8" maxlength="72">

        <br><br>

        <button type="submit">Registrarme</button>

    </form>

    <p>¿Ya tienes cuenta?
        <a href="${pageContext.request.contextPath}/login.jsp">Inicia sesión</a>
    </p>

</body>
</html>

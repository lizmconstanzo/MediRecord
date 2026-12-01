
<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Iniciar sesión - MediRecord</title>
</head>
<body>

    <h1>Iniciar sesión en MediRecord</h1>

    <p>${error}</p>

    <% if ("exitoso".equals(request.getParameter("registro"))) { %>
        <p>¡Tu cuenta fue creada correctamente! Ahora puedes iniciar sesión.</p>
    <% } %>

    <form action="${pageContext.request.contextPath}/login" method="post">

        <label>Correo:</label>
        <input type="email" name="correo" required>

        <br><br>

        <label>Contraseña:</label>
        <input type="password" name="password" required>

        <br><br>

        <button type="submit">Iniciar sesión</button>

    </form>

    <p>¿No tienes cuenta?
        <a href="${pageContext.request.contextPath}/registro.jsp">Regístrate</a>
    </p>

</body>
</html>

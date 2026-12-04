<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Crear cuenta — MediRecord</title>
    <link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&display=swap">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilos.css">
</head>
<body>
<div class="auth">

    <section class="auth-marca">
        <div class="logo">
            <svg width="34" height="34" viewBox="0 0 34 34" aria-hidden="true">
                <rect width="34" height="34" rx="9" fill="#fff"/>
                <g transform="rotate(-45 17 17)">
                    <rect x="7" y="11.5" width="20" height="11" rx="5.5" fill="#0F766E"/>
                    <path d="M17 11.5h5.5a5.5 5.5 0 0 1 0 11H17z" fill="#0B5C56"/>
                </g>
            </svg>
            <span>Medirecord</span>
        </div>
        <div>
            <h1>Empieza a llevar el control de tus dosis.</h1>
            <p>Crea tu cuenta para registrar tus medicamentos y organizar tus horarios.</p>
        </div>
        <span></span>
    </section>

    <section class="auth-form">
        <form class="tarjeta auth-tarjeta" action="${pageContext.request.contextPath}/registro" method="post">
            <div>
                <h2>Crear cuenta</h2>
                <p class="suave">Solo te tomará un minuto.</p>
            </div>

            <c:if test="${not empty error}">
                <div class="mensaje mensaje-error" role="alert"><c:out value="${error}" /></div>
            </c:if>

            <div class="campo">
                <label for="nombre">Nombre</label>
                <input type="text" id="nombre" name="nombre" required maxlength="100" autocomplete="name"
                       value="<c:out value='${param.nombre}' />" />
            </div>

            <div class="campo">
                <label for="correo">Correo</label>
                <input type="email" id="correo" name="correo" required maxlength="120" autocomplete="email"
                       placeholder="tucorreo@ejemplo.com"
                       value="<c:out value='${param.correo}' />" />
            </div>

            <div class="campo">
                <label for="password">Contraseña</label>
                <input type="password" id="password" name="password" required
                       minlength="8" maxlength="72" autocomplete="new-password" />
                <span class="ayuda">Mínimo 8 caracteres.</span>
            </div>

            <button type="submit" class="btn btn-p">Crear cuenta</button>

            <p class="pie">¿Ya tienes cuenta?
                <a href="${pageContext.request.contextPath}/login.jsp">Iniciar sesión</a>
            </p>
        </form>
    </section>

</div>
</body>
</html>
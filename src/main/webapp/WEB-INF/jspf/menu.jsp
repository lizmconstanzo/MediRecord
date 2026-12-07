<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<aside class="sidebar">
    <div class="marca">
        <svg width="34" height="34" viewBox="0 0 34 34" aria-hidden="true">
            <rect width="34" height="34" rx="9" fill="#0F766E"/>
            <g transform="rotate(-45 17 17)">
                <rect x="7" y="11.5" width="20" height="11" rx="5.5" fill="#fff"/>
                <path d="M17 11.5h5.5a5.5 5.5 0 0 1 0 11H17z" fill="#9FD8CF"/>
            </g>
        </svg>
        <span>Medirecord</span>
    </div>

    <nav class="menu" aria-label="Principal">
        <a href="${pageContext.request.contextPath}/tomas"
           class="${param.activo == 'hoy' ? 'activo' : ''}"
           ${param.activo == 'hoy' ? 'aria-current="page"' : ''}>Hoy</a>
        <a href="${pageContext.request.contextPath}/medicamentos"
           class="${param.activo == 'medicamentos' ? 'activo' : ''}"
           ${param.activo == 'medicamentos' ? 'aria-current="page"' : ''}>Medicamentos</a>
        <a href="${pageContext.request.contextPath}/tratamientos"
           class="${param.activo == 'tratamientos' ? 'activo' : ''}"
           ${param.activo == 'tratamientos' ? 'aria-current="page"' : ''}>Tratamientos</a>
        <a href="${pageContext.request.contextPath}/tomas?vista=historial"
           class="${param.activo == 'historial' ? 'activo' : ''}"
           ${param.activo == 'historial' ? 'aria-current="page"' : ''}>Historial</a>
		<a href="${pageContext.request.contextPath}/avisos-metricas"
		   class="${param.activo == 'avisos-metricas' ? 'activo' : ''}"
		   ${param.activo == 'avisos-metricas' ? 'aria-current="page"' : ''}>Avisos y Métricas</a>
    </nav>

    <div class="sidebar-pie">
        <span class="usuario"><c:out value="${sessionScope.usuario.nombre}" /></span>
        <form action="${pageContext.request.contextPath}/logout" method="post">
            <button type="submit" class="btn btn-s">Cerrar sesión</button>
        </form>
    </div>
</aside>
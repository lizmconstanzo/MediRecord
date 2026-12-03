<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%-- Menú lateral reutilizable. Uso:
     <jsp:include page="/WEB-INF/jspf/menu.jsp"><jsp:param name="activo" value="medicamentos" /></jsp:include> --%>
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
        <a href="${pageContext.request.contextPath}/index.jsp"
           class="${param.activo == 'hoy' ? 'activo' : ''}">Hoy</a>
        <a href="${pageContext.request.contextPath}/medicamentos"
           class="${param.activo == 'medicamentos' ? 'activo' : ''}"
           ${param.activo == 'medicamentos' ? 'aria-current="page"' : ''}>Medicamentos</a>
        <span class="deshabilitado" title="Próximamente">Historial</span>
    </nav>
</aside>

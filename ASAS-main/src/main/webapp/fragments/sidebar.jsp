<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" isELIgnored="true" %>
<%
    String activePage = (String) request.getAttribute("activePage");
    if (activePage == null) {
        activePage = "";
    }

    String ctxPath = request.getContextPath();
    String userNombreSidebar = (String) session.getAttribute("usuarioNombre");
    if (userNombreSidebar == null || userNombreSidebar.trim().isEmpty()) {
        userNombreSidebar = "Usuario";
    }

    String initials = "US";
    String[] namePartsSidebar = userNombreSidebar.trim().split("\\s+");
    if (namePartsSidebar.length >= 2) {
        initials = (namePartsSidebar[0].substring(0, 1) + namePartsSidebar[1].substring(0, 1)).toUpperCase();
    } else if (namePartsSidebar.length == 1 && namePartsSidebar[0].length() >= 1) {
        initials = namePartsSidebar[0].substring(0, Math.min(2, namePartsSidebar[0].length())).toUpperCase();
    }
%>
<script nonce="<%= request.getAttribute("csp_nonce") %>">
    window.csrfToken = '<%= com.importease.proyecto.service.CsrfUtil.getToken(session).replace("\\", "\\\\").replace("'", "\\'") %>';
    (function() {
        if (localStorage.getItem('dark_mode') === 'true') {
            document.documentElement.classList.add('dark-mode');
        }
    })();
</script>

<link rel="stylesheet" href="css/sidebar.css">
<script nonce="<%= request.getAttribute("csp_nonce") %>" src="js/ux-enhancements.js" defer></script>
<script nonce="<%= request.getAttribute("csp_nonce") %>" src="js/csp-bindings.js" defer></script>

<!-- Mobile sidebar backdrop -->
<div id="sidebarBackdrop" class="sidebar-backdrop"></div>

<aside id="appSidebar" class="app-sidebar w-64 bg-[var(--nav-bg)] border-r border-[var(--nav-border)] flex flex-col h-full z-50 shrink-0 select-none text-[var(--nav-text)] font-['Outfit'] shadow-2xl">
    <div class="sidebar-brand">
        <a href="<%= ctxPath %>/dashboard.jsp" class="sidebar-brand__link">
            <div class="sidebar-brand__logo">
                <svg role="img" aria-label="Logo" class="w-6 h-6 text-white" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
                    <path d="M21 16V8a2 2 0 0 0-1-1.73l-7-4a2 2 0 0 0-2 0l-7 4A2 2 0 0 0 3 8v8a2 2 0 0 0 1 1.73l7 4a2 2 0 0 0 2 0l7-4A2 2 0 0 0 21 16z"></path>
                    <polyline points="3.27 6.96 12 12.01 20.73 6.96"></polyline>
                    <line x1="12" y1="22.08" x2="12" y2="12"></line>
                </svg>
            </div>
            <div class="min-w-0">
                <div class="sidebar-brand__title">ImportEase</div>
                <p class="sidebar-brand__subtitle">Plataforma aduanera</p>
            </div>
        </a>
        <button class="mobile-toggle flex lg:hidden items-center justify-center w-9 h-9 rounded-xl bg-white/10 hover:bg-white/16 transition-all border border-white/10 text-white" aria-label="Cerrar menú lateral">
            <svg role="img" aria-label="Cerrar" class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" d="M6 18L18 6M6 6l12 12"/>
            </svg>
        </button>
    </div>

    <nav class="flex-1 px-3 py-4 overflow-y-auto custom-scrollbar flex flex-col gap-1" role="navigation" aria-label="Navegación principal">
        <% boolean isInicio = "dashboard".equals(activePage); %>
        <a href="<%= ctxPath %>/dashboard.jsp" class="sidebar-nav-item <%= isInicio ? "is-active" : "" %>">
            <svg role="img" aria-label="Inicio" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" d="M2.25 12l8.954-8.955c.44-.439 1.152-.439 1.591 0L21.75 12M4.5 9.75v10.125c0 .621.504 1.125 1.125 1.125H9.75v-4.875c0-.621.504-1.125 1.125-1.125h2.25c.621 0 1.125.504 1.125 1.125V21h4.125c.621 0 1.125-.504 1.125-1.125V9.75M8.25 21h8.25"/>
            </svg>
            <span>Inicio</span>
        </a>

        <% boolean isMiImportacion =
            "evaluacion".equals(activePage) ||
            "documentos".equals(activePage) ||
            "aduanas".equals(activePage) ||
            "permisos".equals(activePage); %>
        <a href="<%= ctxPath %>/evaluacion.jsp" class="sidebar-nav-item <%= isMiImportacion ? "is-active" : "" %>">
            <svg role="img" aria-label="Nueva importación" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" d="M20.25 7.5l-.625 10.632a2.25 2.25 0 01-2.247 2.118H6.622a2.25 2.25 0 01-2.247-2.118L3.75 7.5M10 11.25h4M3.375 7.5h17.25c.621 0 1.125-.504 1.125-1.125v-1.5c0-.621-.504-1.125-1.125-1.125H3.375c-.621 0-1.125.504-1.125 1.125v1.5c0 .621.504 1.125 1.125 1.125z"/>
            </svg>
            <span>Nueva importación</span>
        </a>

        <% boolean isExpedientes =
            "seguimiento".equals(activePage) ||
            "historial".equals(activePage) ||
            "expediente".equals(activePage) ||
            "expediente-aduanero".equals(activePage); %>
        <a href="<%= ctxPath %>/seguimiento.jsp" class="sidebar-nav-item <%= isExpedientes ? "is-active" : "" %>">
            <svg role="img" aria-label="Mis importaciones" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" d="M21 21l-5.197-5.197m0 0A7.5 7.5 0 105.196 5.196a7.5 7.5 0 0010.607 10.607z"/>
            </svg>
            <span>Mis importaciones</span>
        </a>

        <% boolean isAprender = "aprender".equals(activePage); %>
        <a href="<%= ctxPath %>/aprender.jsp" class="sidebar-nav-item <%= isAprender ? "is-active" : "" %>">
            <svg role="img" aria-label="Aprender" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" d="M19.5 14.25v-2.625a3.375 3.375 0 00-3.375-3.375h-1.5A1.125 1.125 0 0113.5 7.125v-1.5a3.375 3.375 0 00-3.375-3.375H8.25m0 12.75h7.5m-7.5 3H12M10.5 2.25H5.625c-.621 0-1.125.504-1.125 1.125v17.25c0 .621.504 1.125 1.125 1.125h12.75c.621 0 1.125-.504 1.125-1.125V11.25a9 9 0 00-9-9z"/>
            </svg>
            <span>Aprender</span>
        </a>

        <% boolean isAyuda = "ayuda".equals(activePage); %>
        <a href="<%= ctxPath %>/ayuda.jsp" class="sidebar-nav-item <%= isAyuda ? "is-active" : "" %>">
            <svg role="img" aria-label="Ayuda" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" d="M9.879 7.519c1.171-1.025 3.071-1.025 4.242 0 1.172 1.025 1.172 2.687 0 3.712-.203.179-.43.326-.67.442-.745.361-1.45.999-1.45 1.827v.75M21 12a9 9 0 11-18 0 9 9 0 0118 0zm-9 5.25h.008v.008H12v-.008z"/>
            </svg>
            <span>Ayuda</span>
        </a>

        <div class="sidebar-divider"></div>

        <% boolean isPerfil = "perfil".equals(activePage); %>
        <a href="<%= ctxPath %>/perfil.jsp" class="sidebar-nav-item <%= isPerfil ? "is-active" : "" %>">
            <svg role="img" aria-label="Mi cuenta" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" d="M15.75 6a3.75 3.75 0 11-7.5 0 3.75 3.75 0 017.5 0zM4.501 20.118a7.5 7.5 0 0114.998 0A17.933 17.933 0 0112 21.75c-2.676 0-5.216-.584-7.499-1.632z"/>
            </svg>
            <span>Mi cuenta</span>
        </a>
    </nav>

    <div class="sidebar-support-card">
        <div class="sidebar-support-avatar-wrap">
            <div class="sidebar-support-avatar">
                <svg role="img" aria-label="Soporte" viewBox="0 0 24 24" width="22" height="22" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <path d="M4 18a8 8 0 0 1 16 0" />
                    <circle cx="12" cy="10" r="4" />
                    <path d="M8 10a4 4 0 0 1 8 0" />
                    <rect x="6" y="9" width="2" height="3" rx="1" fill="currentColor" />
                    <rect x="16" y="9" width="2" height="3" rx="1" fill="currentColor" />
                    <path d="M16 11c0 2-2 2-2 2" />
                </svg>
            </div>
        </div>
        <div class="sidebar-support-content">
            <span class="sidebar-support-title">¿Necesitas ayuda?</span>
            <span class="sidebar-support-subtitle">Estamos aquí para acompañarte</span>
            <button type="button" class="sidebar-support-link" id="sidebar-support-contact-btn">
                Contactar soporte &rarr;
            </button>
        </div>
    </div>
</aside>

<jsp:include page="/fragments/helpModal.jsp" />

<script nonce="<%= request.getAttribute("csp_nonce") %>">
function confirmLogout() {
    if (confirm('¿Deseas cerrar sesión?')) {
        doLogout();
    }
}

async function doLogout() {
    const ctxPath = '<%= ctxPath.replace("\\", "\\\\").replace("'", "\\'") %>';
    try {
        await fetch(ctxPath + '/api/logout', {
            method: 'POST',
            headers: { 'X-CSRF-TOKEN': window.csrfToken || '' },
            credentials: 'same-origin'
        });
    } catch (e) {}
    window.location.replace(ctxPath + '/login.jsp');
}

document.getElementById('sidebar-support-contact-btn')?.addEventListener('click', function() { openHelpModal(); });
</script>

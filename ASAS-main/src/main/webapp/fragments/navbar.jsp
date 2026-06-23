<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" isELIgnored="true" %>
<%@ page import="com.importease.proyecto.service.HtmlUtil" %>
<%
    String activePage = (String) request.getAttribute("activePage");
    if (activePage == null) {
        activePage = "";
    }

    String ctxPath = request.getContextPath();
    String userNombreTop = (String) session.getAttribute("usuarioNombre");
    if (userNombreTop == null || userNombreTop.trim().isEmpty()) {
        userNombreTop = "Usuario";
    }
    String userEmailTop = (String) session.getAttribute("usuarioEmail");
    if (userEmailTop == null || userEmailTop.trim().isEmpty()) {
        userEmailTop = (String) session.getAttribute("usuario");
    }
    if (userEmailTop == null) {
        userEmailTop = "";
    }
    String initialsTop = "US";
    String[] partsTop = userNombreTop.trim().split("\\s+");
    if (partsTop.length >= 2) {
        initialsTop = (partsTop[0].substring(0, 1) + partsTop[1].substring(0, 1)).toUpperCase();
    } else if (partsTop.length == 1 && partsTop[0].length() >= 1) {
        initialsTop = partsTop[0].substring(0, Math.min(2, partsTop[0].length())).toUpperCase();
    }

    String pageTitle;
    String pageHint;
    if ("evaluacion".equals(activePage)) {
        pageTitle = "Nueva Importación";
        pageHint = "Configura tu producto y sigue el flujo oficial";
    } else if ("seguimiento".equals(activePage) || "historial".equals(activePage)) {
        pageTitle = "Mis Importaciones";
        pageHint = "Revisa el estado, el detalle y el expediente";
    } else if ("aprender".equals(activePage)) {
        pageTitle = "Aprender";
        pageHint = "Cursos, glosario y contenidos clave";
    } else if ("ayuda".equals(activePage)) {
        pageTitle = "Ayuda";
        pageHint = "Soporte y preguntas frecuentes";
    } else if ("perfil".equals(activePage)) {
        pageTitle = "Mi Cuenta";
        pageHint = "Cuenta, seguridad y preferencias";
    } else {
        pageTitle = "Inicio";
        pageHint = "Panel principal de ImportEase";
    }
%>
<header class="topbar-shell">
    <div class="flex items-center gap-3 min-w-0">
        <button type="button" id="toggleSidebarBtn" class="mobile-toggle" aria-label="Abrir menú lateral">
            <svg role="img" aria-label="Menú" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" d="M3.75 6.75h16.5M3.75 12h16.5m-16.5 5.25h16.5"/>
            </svg>
        </button>

        <div class="topbar-status min-w-0">
            <span class="topbar-status__dot"></span>
            <span class="truncate"><%= HtmlUtil.escape(pageTitle) %></span>
        </div>
        <span class="hidden md:inline text-[11px] font-semibold text-[var(--text-tertiary)] truncate"><%= HtmlUtil.escape(pageHint) %></span>
    </div>

    <div class="flex items-center gap-3">
        <% if ("dashboard".equals(activePage)) { %>
            <a href="<%= ctxPath %>/evaluacion.jsp?step=1" class="btn-primary hidden sm:inline-flex" id="db-start-btn">
                Nueva importación
            </a>
            <a href="<%= ctxPath %>/seguimiento.jsp" class="btn-outline hidden sm:inline-flex" id="db-notif-btn">
                Mis importaciones
            </a>
        <% } else { %>
            <a href="<%= ctxPath %>/dashboard.jsp" class="btn-outline hidden sm:inline-flex">
                Inicio
            </a>
            <a href="<%= ctxPath %>/evaluacion.jsp?step=1" class="btn-primary hidden sm:inline-flex">
                Nueva importación
            </a>
        <% } %>

        <div class="user-dropdown">
            <button type="button" class="user-dropdown__trigger" id="ie-avatar-btn" aria-haspopup="true" aria-expanded="false">
                <span class="user-dropdown__avatar"><%= HtmlUtil.escape(initialsTop) %></span>
                <span class="hidden sm:inline"><%= HtmlUtil.escape(userNombreTop) %></span>
                <svg role="img" aria-label="Desplegar" class="w-3.5 h-3.5 text-[var(--text-tertiary)]" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" d="M19.5 8.25l-7.5 7.5-7.5-7.5"/>
                </svg>
            </button>
            <div id="ie-user-dd" class="ie-user-dd user-dropdown__menu" role="menu">
                <div class="ie-user-dd-header user-dropdown__header">
                    <p class="user-dropdown__name"><%= HtmlUtil.escape(userNombreTop) %></p>
                    <p class="user-dropdown__email"><%= HtmlUtil.escape(userEmailTop) %></p>
                </div>
                <a href="<%= ctxPath %>/dashboard.jsp" class="user-dropdown__item" role="menuitem">
                    <svg role="img" aria-label="Inicio" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" d="M2.25 12l8.954-8.955c.44-.439 1.152-.439 1.591 0L21.75 12M4.5 9.75v10.125c0 .621.504 1.125 1.125 1.125H9.75v-4.875c0-.621.504-1.125 1.125-1.125h2.25c.621 0 1.125.504 1.125 1.125V21h4.125c.621 0 1.125-.504 1.125-1.125V9.75M8.25 21h8.25"/>
                    </svg>
                    Inicio
                </a>
                <a href="<%= ctxPath %>/evaluacion.jsp?step=1" class="user-dropdown__item" role="menuitem">
                    <svg role="img" aria-label="Nueva importación" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" d="M20.25 7.5l-.625 10.632a2.25 2.25 0 01-2.247 2.118H6.622a2.25 2.25 0 01-2.247-2.118L3.75 7.5M10 11.25h4M3.375 7.5h17.25c.621 0 1.125-.504 1.125-1.125v-1.5c0-.621-.504-1.125-1.125-1.125H3.375c-.621 0-1.125.504-1.125 1.125v1.5c0 .621.504 1.125 1.125 1.125z"/>
                    </svg>
                    Nueva importación
                </a>
                <a href="<%= ctxPath %>/seguimiento.jsp" class="user-dropdown__item" role="menuitem">
                    <svg role="img" aria-label="Mis importaciones" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" d="M21 21l-5.197-5.197m0 0A7.5 7.5 0 105.196 5.196a7.5 7.5 0 0010.607 10.607z"/>
                    </svg>
                    Mis importaciones
                </a>
                <a href="<%= ctxPath %>/aprender.jsp" class="user-dropdown__item" role="menuitem">
                    <svg role="img" aria-label="Aprender" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" d="M19.5 14.25v-2.625a3.375 3.375 0 00-3.375-3.375h-1.5A1.125 1.125 0 0113.5 7.125v-1.5a3.375 3.375 0 00-3.375-3.375H8.25m0 12.75h7.5m-7.5 3H12M10.5 2.25H5.625c-.621 0-1.125.504-1.125 1.125v17.25c0 .621.504 1.125 1.125 1.125h12.75c.621 0 1.125-.504 1.125-1.125V11.25a9 9 0 00-9-9z"/>
                    </svg>
                    Aprender
                </a>
                <a href="<%= ctxPath %>/ayuda.jsp" class="user-dropdown__item" role="menuitem">
                    <svg role="img" aria-label="Ayuda" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" d="M9.879 7.519c1.171-1.025 3.071-1.025 4.242 0 1.172 1.025 1.172 2.687 0 3.712-.203.179-.43.326-.67.442-.745.361-1.45.999-1.45 1.827v.75M21 12a9 9 0 11-18 0 9 9 0 0118 0zm-9 5.25h.008v.008H12v-.008z"/>
                    </svg>
                    Ayuda
                </a>
                <a href="<%= ctxPath %>/perfil.jsp" class="user-dropdown__item" role="menuitem">
                    <svg role="img" aria-label="Mi cuenta" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" d="M15.75 6a3.75 3.75 0 11-7.5 0 3.75 3.75 0 017.5 0zM4.501 20.118a7.5 7.5 0 0114.998 0A17.933 17.933 0 0112 21.75c-2.676 0-5.216-.584-7.499-1.632z"/>
                    </svg>
                    Mi cuenta
                </a>
                <div class="user-dropdown__divider"></div>
                <button type="button" class="user-dropdown__item" id="header-logout-btn" role="menuitem">
                    <svg role="img" aria-label="Cerrar sesión" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" d="M15.75 9V5.25A2.25 2.25 0 0013.5 3h-6a2.25 2.25 0 00-2.25 2.25v13.5A2.25 2.25 0 007.5 21h6a2.25 2.25 0 002.25-2.25V15M12 9l-3 3m0 0l3 3m-3-3h12.75"/>
                    </svg>
                    Cerrar sesión
                </button>
            </div>
        </div>
    </div>
</header>

<script nonce="<%= request.getAttribute("csp_nonce") %>">
    function toggleUserDropdown() {
        const menu = document.getElementById('ie-user-dd');
        if (!menu) return;
        const isOpen = menu.classList.contains('open');
        menu.classList.toggle('open');
        menu.classList.toggle('is-open');
        const trigger = document.getElementById('ie-avatar-btn');
        if (trigger) trigger.setAttribute('aria-expanded', String(!isOpen));
    }

    document.addEventListener('click', function(event) {
        const dropdown = document.querySelector('.user-dropdown');
        const menu = document.getElementById('ie-user-dd');
        if (dropdown && menu && !dropdown.contains(event.target)) {
            menu.classList.remove('open');
            menu.classList.remove('is-open');
            const trigger = document.getElementById('ie-avatar-btn');
            if (trigger) trigger.setAttribute('aria-expanded', 'false');
        }
    });

    document.addEventListener('keydown', function(e) {
        if (e.key === 'Escape') {
            const menu = document.getElementById('ie-user-dd');
            if (menu && (menu.classList.contains('open') || menu.classList.contains('is-open'))) {
                menu.classList.remove('open');
                menu.classList.remove('is-open');
                const trigger = document.getElementById('ie-avatar-btn');
                if (trigger) trigger.setAttribute('aria-expanded', 'false');
            }
        }
    });
    
    document.getElementById('toggleSidebarBtn')?.addEventListener('click', toggleSidebar);
    document.getElementById('ie-avatar-btn')?.addEventListener('click', toggleUserDropdown);
    document.getElementById('header-logout-btn')?.addEventListener('click', doLogout);
</script>

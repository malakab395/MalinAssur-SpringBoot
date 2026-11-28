
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>

<%
    String adminPath = (String) request.getAttribute("jakarta.servlet.forward.request_uri");

    if (adminPath == null) {
        adminPath = request.getRequestURI();
    }

    boolean adminUsers = adminPath.contains("/admin/users");
%>

<aside class="client-sidebar">

    <div class="sidebar-heading">
        <span class="sidebar-section-title">ESPACE ADMINISTRATEUR</span>
    </div>

    <nav class="sidebar-menu" aria-label="Navigation administrateur">

        <a href="${pageContext.request.contextPath}/admin/dashboard"
           class="sidebar-link <%= adminPath.contains("/admin/dashboard") ? "active" : "" %>">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round">
                <rect x="3" y="3" width="7" height="7" rx="1"/>
                <rect x="14" y="3" width="7" height="7" rx="1"/>
                <rect x="3" y="14" width="7" height="7" rx="1"/>
                <rect x="14" y="14" width="7" height="7" rx="1"/>
            </svg>
            Tableau de bord
        </a>

        <a href="${pageContext.request.contextPath}/admin/users"
           class="sidebar-link <%= adminUsers ? "active" : "" %>">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round">
                <circle cx="9" cy="7" r="4"/>
                <path d="M2 21v-2a7 7 0 0 1 14 0v2M17 3a4 4 0 0 1 0 8M19 14a6 6 0 0 1 3 5v2"/>
            </svg>
            Utilisateurs
        </a>

        <a href="${pageContext.request.contextPath}/admin/contracts"
           class="sidebar-link <%= adminPath.contains("/admin/contracts") ? "active" : "" %>">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round">
                <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/>
                <path d="M14 2v6h6M8 13h8M8 17h8"/>
            </svg>
            Contrats
        </a>

        <a href="${pageContext.request.contextPath}/admin/claims"
            class="sidebar-link <%= adminPath.contains("/admin/claims") ? "active" : "" %>">

            <svg viewBox="0 0 24 24" fill="none"
                  stroke="currentColor" stroke-width="1.7"
                  stroke-linecap="round" stroke-linejoin="round">

               <rect x="5" y="4" width="14" height="18" rx="2"/>
               <rect x="9" y="2" width="6" height="4" rx="1"/>
               <path d="M9 11h6M9 15h6M9 19h4"/>

            </svg>

            Sinistres
        </a>


        <a href="${pageContext.request.contextPath}/admin/insurance-types"
           class="sidebar-link <%= adminPath.contains("/admin/insurance-types") ? "active" : "" %>">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round">
                <rect x="3" y="3" width="7" height="7" rx="1"/>
                <rect x="14" y="3" width="7" height="7" rx="1"/>
                <rect x="3" y="14" width="7" height="7" rx="1"/>
                <rect x="14" y="14" width="7" height="7" rx="1"/>
            </svg>
            Types d'assurance
        </a>

        <a href="${pageContext.request.contextPath}/admin/guarantees"
           class="sidebar-link <%= adminPath.contains("/admin/guarantees") ? "active" : "" %>">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round">
                <path d="M12 22s8-4 8-11V5l-8-3-8 3v6c0 7 8 11 8 11z"/>
                <path d="m9 12 2 2 4-4"/>
            </svg>
            Garanties
        </a>

    </nav>

    <div class="sidebar-bottom">
        <a href="${pageContext.request.contextPath}/logout"
           class="sidebar-link">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round">
                <path d="M10 17l5-5-5-5M15 12H3"/>
                <path d="M12 3h7a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2h-7"/>
            </svg>
            Déconnexion
        </a>
    </div>

</aside>

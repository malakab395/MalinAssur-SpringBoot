
<%@ page pageEncoding="UTF-8" %>

<%
    String clientPath = (String) request.getAttribute("jakarta.servlet.forward.request_uri");

    if (clientPath == null) {
        clientPath = request.getRequestURI();
    }
%>

<aside class="client-sidebar">

    <div class="sidebar-heading">
        <span class="sidebar-section-title">ESPACE CLIENT</span>
    </div>

    <nav class="sidebar-menu" aria-label="Navigation client">

        <a href="${pageContext.request.contextPath}/client/dashboard"
           class="sidebar-link <%= clientPath.contains("/client/dashboard") ? "active" : "" %>">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round">
                <rect x="3" y="3" width="7" height="7" rx="1"/>
                <rect x="14" y="3" width="7" height="7" rx="1"/>
                <rect x="3" y="14" width="7" height="7" rx="1"/>
                <rect x="14" y="14" width="7" height="7" rx="1"/>
            </svg>
            Tableau de bord
        </a>

        <a href="${pageContext.request.contextPath}/client/contracts"
           class="sidebar-link <%= clientPath.contains("/client/contracts") ? "active" : "" %>">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round">
                <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/>
                <path d="M14 2v6h6M8 13h8M8 17h8"/>
            </svg>
            Mes contrats
        </a>

        <a href="${pageContext.request.contextPath}/client/guarantees"
           class="sidebar-link <%= clientPath.contains("/client/guarantees") ? "active" : "" %>">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round">
                <path d="M12 22s8-4 8-11V5l-8-3-8 3v6c0 7 8 11 8 11z"/>
                <path d="m9 12 2 2 4-4"/>
            </svg>
            Mes garanties
        </a>

        <a href="${pageContext.request.contextPath}/client/payments"
           class="sidebar-link <%= clientPath.contains("/client/payments") ? "active" : "" %>">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round">
                <rect x="2" y="5" width="20" height="14" rx="3"/>
                <path d="M2 10h20M6 15h4"/>
            </svg>
            Mes paiements
        </a>

        <a href="${pageContext.request.contextPath}/client/claims"
           class="sidebar-link <%= clientPath.contains("/client/claims") ? "active" : "" %>">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round">
                <rect x="5" y="4" width="14" height="18" rx="2"/>
                <rect x="9" y="2" width="6" height="4" rx="1"/>
                <path d="M9 11h6M9 15h6M9 19h4"/>
            </svg>
            Mes sinistres
        </a>

        <a href="${pageContext.request.contextPath}/client/chatbot"
           class="sidebar-link <%= clientPath.contains("/client/chatbot") ? "active" : "" %>">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round">
                <path d="m12 3 2.5 6.5L21 12l-6.5 2.5L12 21l-2.5-6.5L3 12l6.5-2.5L12 3z"/>
                <path d="M20 2v4M18 4h4"/>
            </svg>
            Assistant IA
        </a>

        <a href="${pageContext.request.contextPath}/client/profile"
           class="sidebar-link <%= clientPath.contains("/client/profile") ? "active" : "" %>">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round">
                <circle cx="12" cy="8" r="4"/>
                <path d="M4 21v-2a8 8 0 0 1 16 0v2"/>
            </svg>
            Mon profil
        </a>

        <% if (session.getAttribute("user") instanceof fr.cytech.malinassur.model.AppUser
                && ((fr.cytech.malinassur.model.AppUser) session.getAttribute("user")).getRole() == fr.cytech.malinassur.model.UserRole.AGENT) { %>

        <a href="${pageContext.request.contextPath}/agent/claims"
           class="sidebar-link" style="margin-top:12px;">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round">
                <path d="M3 7h18M17 3l4 4-4 4"/>
                <path d="M21 17H3M7 13l-4 4 4 4"/>
            </svg>
            Retour à l'espace agent
        </a>

        <% } %>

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


<%@ page pageEncoding="UTF-8" %>

<%
    String agentPath = (String) request.getAttribute("jakarta.servlet.forward.request_uri");

    if (agentPath == null) {
        agentPath = request.getRequestURI();
    }
%>

<aside class="client-sidebar">

    <div class="sidebar-heading">
        <span class="sidebar-section-title">ESPACE AGENT</span>
    </div>

    <nav class="sidebar-menu" aria-label="Navigation agent">

        <a href="${pageContext.request.contextPath}/agent/dashboard"
           class="sidebar-link <%= agentPath.contains("/agent/dashboard") ? "active" : "" %>">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round">
                <rect x="3" y="3" width="7" height="7" rx="1"/>
                <rect x="14" y="3" width="7" height="7" rx="1"/>
                <rect x="3" y="14" width="7" height="7" rx="1"/>
                <rect x="14" y="14" width="7" height="7" rx="1"/>
            </svg>
            Tableau de bord
        </a>

        <a href="${pageContext.request.contextPath}/agent/clients"
        class="sidebar-link <%= agentPath.contains("/agent/clients") ? "active" : "" %>">

            <svg viewBox="0 0 24 24" fill="none"
                stroke="currentColor" stroke-width="1.7"
                stroke-linecap="round" stroke-linejoin="round">

                <path d="M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2"/>
                <circle cx="9" cy="7" r="4"/>
                <path d="M22 21v-2a4 4 0 0 0-3-3.87"/>
                <path d="M16 3.13a4 4 0 0 1 0 7.75"/>

            </svg>

            Clients
        </a>


        <a href="${pageContext.request.contextPath}/agent/contracts"
           class="sidebar-link <%= agentPath.contains("/agent/contracts") ? "active" : "" %>">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round">
                <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/>
                <path d="M14 2v6h6M8 13h8M8 17h8"/>
            </svg>
            Contrats
        </a>

        <a href="${pageContext.request.contextPath}/agent/guarantees"
        class="sidebar-link <%= agentPath.contains("/agent/guarantees") ? "active" : "" %>">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round">
                <path d="M12 22s8-4 8-11V5l-8-3-8 3v6c0 7 8 11 8 11z"/>
                <path d="m9 12 2 2 4-4"/>
            </svg>
            Garanties
        </a>

        <a href="${pageContext.request.contextPath}/agent/claims"
           class="sidebar-link <%= agentPath.contains("/agent/claims") ? "active" : "" %>">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round">
                <rect x="5" y="4" width="14" height="18" rx="2"/>
                <rect x="9" y="2" width="6" height="4" rx="1"/>
                <path d="M9 11h6M9 15h6M9 19h4"/>
            </svg>
            Sinistres
        </a>

        <a href="${pageContext.request.contextPath}/agent/payments"
           class="sidebar-link <%= agentPath.contains("/agent/payments") ? "active" : "" %>">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round">
                <rect x="2" y="5" width="20" height="14" rx="3"/>
                <path d="M2 10h20M6 15h4"/>
            </svg>
            Paiements
        </a>

        <a href="${pageContext.request.contextPath}/client/claims"
           class="sidebar-link"
           style="color:#e4c9ce; margin-top:12px;">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round">
                <path d="M3 7h18l-4-4M21 17H3l4 4"/>
            </svg>
            Basculer Espace Client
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


<%@ page pageEncoding="UTF-8" %>
<%@ taglib prefix="navc" uri="jakarta.tags.core" %>

<header class="app-navbar">

    <div class="navbar-brand">
        <span class="brand-symbol">M</span>
        <span class="brand-name">Malin'Assur</span>
    </div>

    <div class="navbar-right">

        <navc:choose>
            <navc:when test="${not empty sessionScope.user}">

                <div class="navbar-user">

                    <div class="user-avatar">
                        <svg viewBox="0 0 24 24"
                             fill="none"
                             stroke="currentColor"
                             stroke-width="1.7"
                             aria-hidden="true">
                            <circle cx="12" cy="8" r="4"/>
                            <path d="M4 21v-2a8 8 0 0 1 16 0v2"/>
                        </svg>
                    </div>

                    <div class="user-info">
                        <span class="user-name">
                            <navc:out value="${sessionScope.user.firstName}"/>
                            <navc:out value="${sessionScope.user.lastName}"/>
                        </span>

                        <span class="user-role">
                            <navc:choose>
                                <navc:when test="${sessionScope.userRole eq 'CLIENT'}">
                                    Espace client
                                </navc:when>
                                <navc:when test="${sessionScope.userRole eq 'AGENT'}">
                                    Espace agent
                                </navc:when>
                                <navc:when test="${sessionScope.userRole eq 'ADMIN'}">
                                    Administrateur
                                </navc:when>
                            </navc:choose>
                        </span>
                    </div>

                </div>

            </navc:when>

            <navc:otherwise>
                <span class="navbar-label">
                    Votre assurance, en toute confiance
                </span>
            </navc:otherwise>

        </navc:choose>

    </div>

</header>

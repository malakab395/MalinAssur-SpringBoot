
<%@ page pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="../includes/header.jsp" %>
<%@ include file="../includes/navbar.jsp" %>

<div class="app-layout">

    <%@ include file="../includes/client/sidebar.jsp" %>

    <main class="app-main">

        <div class="contracts-header">
            <h1>Mon tableau de bord</h1>
            <p>Gérez vos assurances en toute simplicité.</p>
        </div>

        <section class="dashboard-welcome">
            <span class="dashboard-eyebrow">
                VOTRE ESPACE PERSONNEL
            </span>

            <h2>Bonjour, <c:out value="${sessionScope.user.firstName}"/> !</h2>

            <p>Retrouvez toutes vos assurances au même endroit.</p>
        </section>

        <h2 class="dashboard-title">Ma situation en un coup d'œil</h2>

        <div class="dashboard-stats">

            <div class="dashboard-stat">
                <span class="dashboard-icon">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7">
                        <path d="M12 22s8-4 8-11V5l-8-3-8 3v6c0 7 8 11 8 11z"/>
                        <path d="m9 12 2 2 4-4"/>
                    </svg>
                </span>
                <p>Contrats actifs</p>
                <strong><c:out value="${activeContractsCount}" default="—"/></strong>
                <a href="${pageContext.request.contextPath}/client/contracts">
                    Consulter mes contrats →
                </a>
            </div>

            <div class="dashboard-stat">
                <span class="dashboard-icon">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7">
                        <rect x="5" y="4" width="14" height="18" rx="2"/>
                        <rect x="9" y="2" width="6" height="4" rx="1"/>
                        <path d="M9 11h6M9 15h6M9 19h4"/>
                    </svg>
                </span>
                <p>Sinistres en cours</p>
                <strong><c:out value="${pendingClaimsCount}" default="—"/></strong>
                <a href="${pageContext.request.contextPath}/client/claims">
                    Suivre mes dossiers →
                </a>
            </div>

            <div class="dashboard-stat">
                <span class="dashboard-icon">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7">
                        <rect x="2" y="5" width="20" height="14" rx="3"/>
                        <path d="M2 10h20M6 15h4"/>
                    </svg>
                </span>
                <p>Prochaine échéance</p>
                <strong><c:out value="${nextPayment}" default="—"/></strong>
                <a href="${pageContext.request.contextPath}/client/payments">
                    Consulter mes paiements →
                </a>
            </div>

        </div>

        <div class="dashboard-overview">

            <section class="dashboard-panel">

                <div class="dashboard-panel-header">
                    <h2>Mes contrats</h2>
                    <a href="${pageContext.request.contextPath}/client/contracts">
                        Tout afficher →
                    </a>
                </div>

                <div class="dashboard-empty">
                    <p>Les informations de vos contrats seront affichées ici.</p>
                </div>

            </section>

            <section class="dashboard-panel">

                <div class="dashboard-panel-header">
                    <h2>Activité récente</h2>
                </div>

                <div class="dashboard-empty">
                    <p>Retrouvez ici le suivi de vos dernières démarches.</p>
                </div>

            </section>

        </div>

        <section class="dashboard-action">

            <div>
                <h3>Besoin de déclarer un sinistre ?</h3>
                <p>Effectuez votre déclaration et suivez votre dossier en ligne.</p>
            </div>

            <a class="dashboard-action-btn"
               href="${pageContext.request.contextPath}/client/claims">
                Accéder à mes sinistres →
            </a>

        </section>

    </main>

</div>

<%@ include file="../includes/footer.jsp" %>

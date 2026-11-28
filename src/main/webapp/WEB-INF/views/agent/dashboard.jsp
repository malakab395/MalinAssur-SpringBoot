
<%@ page pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="../includes/header.jsp" %>
<%@ include file="../includes/navbar.jsp" %>

<div class="app-layout">

    <%@ include file="../includes/agent/sidebar.jsp" %>

    <main class="app-main">

        <div class="contracts-header">
            <h1>Tableau de bord</h1>
            <p>Pilotez vos activités et suivez vos dossiers.</p>
        </div>

        <section class="dashboard-welcome">

            <span class="dashboard-eyebrow">
                VOTRE ESPACE AGENT
            </span>

            <h2>Bonjour, <c:out value="${sessionScope.user.firstName}"/> !</h2>

            <p>Retrouvez vos indicateurs et gérez vos activités quotidiennes.</p>

        </section>

        <h2 class="dashboard-title">Vue d'ensemble de l'activité</h2>

        <div class="dashboard-stats dashboard-stats-four">

            <div class="dashboard-stat">

                <span class="dashboard-icon">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7">
                        <circle cx="9" cy="7" r="4"/>
                        <path d="M2 21v-2a4 4 0 0 1 4-4h6a4 4 0 0 1 4 4v2"/>
                        <path d="M16 3a4 4 0 0 1 0 8M22 21v-2a4 4 0 0 0-3-4"/>
                    </svg>
                </span>

                <p>Clients</p>
                <strong><c:out value="${clientsCount}" default="—"/></strong>

                <a href="${pageContext.request.contextPath}/agent/clients">
                    Consulter les clients →
                </a>

            </div>

            <div class="dashboard-stat">

                <span class="dashboard-icon">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7">
                        <path d="M12 22s8-4 8-11V5l-8-3-8 3v6c0 7 8 11 8 11z"/>
                        <path d="m9 12 2 2 4-4"/>
                    </svg>
                </span>

                <p>Contrats actifs</p>
                <strong><c:out value="${activeContractsCount}" default="—"/></strong>

                <a href="${pageContext.request.contextPath}/agent/contracts">
                    Gérer les contrats →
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

                <p>Sinistres à traiter</p>
                <strong><c:out value="${pendingClaimsCount}" default="—"/></strong>

                <a href="${pageContext.request.contextPath}/agent/claims">
                    Consulter les dossiers →
                </a>

            </div>

            <div class="dashboard-stat">

                <span class="dashboard-icon">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7">
                        <rect x="2" y="5" width="20" height="14" rx="3"/>
                        <path d="M2 10h20M6 15h4"/>
                    </svg>
                </span>

                <p>Paiements en attente</p>
                <strong><c:out value="${pendingPaymentsCount}" default="—"/></strong>

                <a href="${pageContext.request.contextPath}/agent/payments">
                    Gérer les paiements →
                </a>

            </div>

        </div>

        <section class="dashboard-panel dashboard-quick-actions">

            <div class="dashboard-panel-header">
                <h2>Actions rapides</h2>
            </div>

            <div class="dashboard-quick-grid">

                <a href="${pageContext.request.contextPath}/agent/contracts">
                    <strong>Gestion des contrats</strong>
                    <span>Créer, modifier et consulter les contrats.</span>
                </a>

                <a href="${pageContext.request.contextPath}/agent/claims">
                    <strong>Traitement des sinistres</strong>
                    <span>Analyser et suivre les déclarations.</span>
                </a>

                <a href="${pageContext.request.contextPath}/agent/guarantees">
                    <strong>Gestion des garanties</strong>
                    <span>Consulter et gérer les couvertures.</span>
                </a>

                <a href="${pageContext.request.contextPath}/agent/payments">
                    <strong>Gestion des paiements</strong>
                    <span>Enregistrer et suivre les règlements.</span>
                </a>

            </div>

        </section>

    </main>

</div>

<%@ include file="../includes/footer.jsp" %>

<%@ page pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="../includes/header.jsp" %>
<%@ include file="../includes/navbar.jsp" %>

<div class="app-layout">

    <%@ include file="../includes/admin/sidebar.jsp" %>

    <main class="app-main">

        <div class="contracts-header">
            <h1>Tableau de bord</h1>
            <p>Supervisez les activités et les performances de Malin'Assur.</p>
        </div>

        <section class="dashboard-welcome">

            <span class="dashboard-eyebrow">
                ESPACE ADMINISTRATEUR
            </span>

            <h2>Bonjour, <c:out value="${sessionScope.user.firstName}"/> !</h2>

            <p>Retrouvez les indicateurs essentiels de votre plateforme d'assurance.</p>

        </section>

        <h2 class="dashboard-title">Indicateurs clés</h2>

        <div class="dashboard-stats dashboard-stats-four">

            <div class="dashboard-stat">
                <span class="dashboard-icon">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7">
                        <circle cx="9" cy="7" r="4"/>
                        <path d="M2 21v-2a4 4 0 0 1 4-4h6a4 4 0 0 1 4 4v2"/>
                        <path d="M16 3a4 4 0 0 1 0 8M22 21v-2a4 4 0 0 0-3-4"/>
                    </svg>
                </span>

                <p>Total des clients</p>
                <strong><c:out value="${clientsCount}" default="—"/></strong>

                <a href="${pageContext.request.contextPath}/admin/users?role=CLIENT">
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

                <a href="${pageContext.request.contextPath}/admin/contracts">
                    Consulter les contrats →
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

                <p>Total des sinistres</p>
                <strong><c:out value="${claimsCount}" default="—"/></strong>

                <a href="${pageContext.request.contextPath}/admin/claims">
                    Consulter les sinistres →
                </a>
            </div>

            <div class="dashboard-stat">
                <span class="dashboard-icon">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7">
                        <rect x="2" y="5" width="20" height="14" rx="3"/>
                        <path d="M2 10h20M6 15h4"/>
                    </svg>
                </span>

                <p>Chiffre d'affaires encaissé</p>
                <strong><c:out value="${collectedRevenue}" default="—"/>${not empty collectedRevenue ? ' €' : ''}</strong>

                <a href="#financial-performance">
                    Voir le bilan financier →
                </a>
            </div>

        </div>

        <h2 class="dashboard-title">Statistiques et performances</h2>

        <div class="dashboard-overview">

            <section class="dashboard-panel">

                <div class="dashboard-panel-header">
                    <h2>Clients et situation des contrats</h2>
                </div>

                <div class="performance-row">
                    <span>Nouveaux clients (mois en cours)</span>
                    <strong><c:out value="${newClientsCount}" default="—"/></strong>
                </div>

                <div class="performance-row">
                    <span>Contrats actifs</span>
                    <strong><c:out value="${activeContractsCount}" default="—"/></strong>
                </div>

                <div class="performance-row">
                    <span>Contrats expirés</span>
                    <strong><c:out value="${expiredContractsCount}" default="—"/></strong>
                </div>

                <div class="performance-row">
                    <span>Contrats résiliés</span>
                    <strong><c:out value="${terminatedContractsCount}" default="—"/></strong>
                </div>

            </section>

            <section class="dashboard-panel" id="financial-performance">

                <div class="dashboard-panel-header">
                    <h2>Bilan financier</h2>
                </div>

                <div class="performance-row">
                    <span>Chiffre d'affaires encaissé (paiements effectués)</span>
                    <strong><c:out value="${collectedRevenue}" default="—"/>${not empty collectedRevenue ? ' €' : ''}</strong>
                </div>

                <div class="performance-row">
                    <span>Montant total des primes (contrats actifs)</span>
                    <strong><c:out value="${totalPremiums}" default="—"/>${not empty totalPremiums ? ' €' : ''}</strong>
                </div>

                <div class="performance-row">
                    <span>Indemnités versées</span>
                    <strong><c:out value="${totalIndemnities}" default="—"/>${not empty totalIndemnities ? ' €' : ''}</strong>
                </div>

                <div class="performance-row performance-total">
                    <span>Solde (encaissements - indemnisations)</span>
                    <strong><c:out value="${technicalBalance}" default="—"/>${not empty technicalBalance ? ' €' : ''}</strong>
                </div>

            </section>

        </div>

        <div class="dashboard-overview">

            <section class="dashboard-panel">

                <div class="dashboard-panel-header">
                    <h2>Répartition des clients par type d'assurance</h2>
                </div>

                <c:choose>
                    <c:when test="${empty clientsByType}">
                        <div class="dashboard-empty">
                            <p>Aucun client rattaché à un type d'assurance pour le moment.</p>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="stat-hchart">
                            <c:forEach var="pt" items="${clientsByType}">
                                <div class="stat-hbar-item">
                                    <div class="stat-hbar-meta">
                                        <span><c:out value="${pt.label}"/></span>
                                        <strong><c:out value="${pt.count}"/> client(s)</strong>
                                    </div>
                                    <div class="stat-hbar-track">
                                        <div class="stat-hbar-fill" style="width: ${pt.percent}%;"></div>
                                    </div>
                                </div>
                            </c:forEach>
                        </div>
                    </c:otherwise>
                </c:choose>

            </section>

            <section class="dashboard-panel">

                <div class="dashboard-panel-header">
                    <h2>Répartition des contrats par type d'assurance</h2>
                </div>

                <c:choose>

                    <c:when test="${empty contractsByType}">
                        <div class="dashboard-empty">
                            <p>Les données de répartition seront affichées ici.</p>
                        </div>
                    </c:when>

                    <c:otherwise>

                        <c:forEach var="entry" items="${contractsByType}">

                            <div class="performance-row">
                                <span><c:out value="${entry.key}"/></span>
                                <strong><c:out value="${entry.value}"/> contrat(s)</strong>
                            </div>

                        </c:forEach>

                    </c:otherwise>

                </c:choose>

            </section>

        </div>

        <div class="dashboard-overview">

            <section class="dashboard-panel">

                <div class="dashboard-panel-header">
                    <h2>Évolution des nouveaux contrats (6 derniers mois)</h2>
                </div>

                <c:choose>
                    <c:when test="${empty monthlyContracts}">
                        <div class="dashboard-empty">
                            <p>Aucune donnée d'évolution disponible.</p>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="stat-vchart">
                            <c:forEach var="pt" items="${monthlyContracts}">
                                <div class="stat-vbar-col">
                                    <span class="stat-vbar-value"><c:out value="${pt.count}"/></span>
                                    <div class="stat-vbar-stage">
                                        <div class="stat-vbar-fill ${pt.count == 0 ? 'stat-vbar-fill--zero' : ''}"
                                             style="height: ${pt.percent}%;"></div>
                                    </div>
                                    <span class="stat-vbar-label"><c:out value="${pt.label}"/></span>
                                </div>
                            </c:forEach>
                        </div>
                    </c:otherwise>
                </c:choose>

            </section>

            <section class="dashboard-panel">

                <div class="dashboard-panel-header">
                    <h2>Évolution des revenus encaissés (6 derniers mois)</h2>
                </div>

                <c:choose>
                    <c:when test="${empty monthlyRevenue}">
                        <div class="dashboard-empty">
                            <p>Aucune donnée de revenus disponible.</p>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="stat-vchart">
                            <c:forEach var="pt" items="${monthlyRevenue}">
                                <div class="stat-vbar-col">
                                    <span class="stat-vbar-value"><c:out value="${pt.amount}"/> €</span>
                                    <div class="stat-vbar-stage">
                                        <div class="stat-vbar-fill stat-vbar-fill--revenue ${pt.percent == 0 ? 'stat-vbar-fill--zero' : ''}"
                                             style="height: ${pt.percent}%;"></div>
                                    </div>
                                    <span class="stat-vbar-label"><c:out value="${pt.label}"/></span>
                                </div>
                            </c:forEach>
                        </div>
                    </c:otherwise>
                </c:choose>

            </section>

        </div>

    </main>

</div>

<%@ include file="../includes/footer.jsp" %>

<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="../includes/header.jsp" %>
<jsp:include page="/WEB-INF/views/includes/navbar.jsp"/>

<div class="app-layout">
    <jsp:include page="/WEB-INF/views/includes/admin/sidebar.jsp">
        <jsp:param name="activePage" value="${roleFilter == 'CLIENT' ? 'clients' : 'users'}"/>
    </jsp:include>

    <main class="app-main">
        <div class="contracts-header" style="display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; gap: 15px;">
            <div>
                <h1>${roleFilter == 'CLIENT' ? 'Gestion des clients' : 'Gestion des utilisateurs'}</h1>
                <p>Consultez, créez, modifiez ou désactivez les comptes de la plateforme.</p>
            </div>
            <a href="${pageContext.request.contextPath}/admin/users?action=new&role=${not empty roleFilter ? roleFilter : 'CLIENT'}"
               class="btn admin-btn">+ Nouvel utilisateur</a>
        </div>

        <c:if test="${not empty sessionScope.flashSuccess}">
            <div class="alert alert-success">
                <c:out value="${sessionScope.flashSuccess}"/>
            </div>
            <c:remove var="flashSuccess" scope="session"/>
        </c:if>

        <c:if test="${not empty sessionScope.flashError}">
            <div class="alert alert-error">
                <c:out value="${sessionScope.flashError}"/>
            </div>
            <c:remove var="flashError" scope="session"/>
        </c:if>

        <!-- Barre de recherche et filtre -->
        <form method="get" action="${pageContext.request.contextPath}/admin/users"
            class="directory-search">
            <input type="text" name="q" value="<c:out value='${keyword}'/>" class="admin-input"
                   placeholder="Rechercher par nom, prénom ou e-mail...">
            <select name="role" class="admin-select">
                <option value="">Tous les rôles</option>
                <c:forEach var="r" items="${roles}">
                    <option value="${r}" ${roleFilter == r.name() ? 'selected' : ''}>${r}</option>
                </c:forEach>
            </select>
            <button type="submit" class="btn admin-btn">Filtrer</button>
            <a href="${pageContext.request.contextPath}/admin/users" class="btn admin-btn admin-btn-secondary">Réinitialiser</a>
        </form>

        <!-- Tableau des utilisateurs -->
        <div class="admin-table-wrap">
            <table class="admin-table">
                <thead>
                <tr>
                    <th>ID</th>
                    <th>Nom complet</th>
                    <th>E-mail</th>
                    <th>Rôle</th>
                    <th>Statut</th>
                    <th>Actions</th>
                </tr>
                </thead>
                <tbody>
                <c:choose>
                    <c:when test="${empty users}">
                        <tr>
                            <td colspan="6" style="text-align: center; padding: 32px; color: var(--muted);">
                                Aucun utilisateur trouvé.
                            </td>
                        </tr>
                    </c:when>
                    <c:otherwise>
                        <c:forEach var="u" items="${users}">
                            <tr>
                                <td>#${u.id}</td>
                                <td><strong><c:out value="${u.fullName}"/></strong></td>
                                <td><c:out value="${u.email}"/></td>
                                <td>${u.role}</td>
                                <td>
                                    <span class="contract-status ${u.active ? 'status-ACTIF' : 'status-RESILIE'}">
                                        ${u.active ? 'ACTIF' : 'DÉSACTIVÉ'}
                                    </span>
                                </td>
                                <td>
                                    <div style="display: flex; gap: 8px; flex-wrap: wrap;">
                                        <a href="${pageContext.request.contextPath}/admin/users?action=edit&id=${u.id}"
                                           class="btn admin-btn admin-btn-secondary">Modifier</a>

                                        <form method="post" action="${pageContext.request.contextPath}/admin/users" style="margin: 0;">
                                            <input type="hidden" name="action" value="toggleStatus">
                                            <input type="hidden" name="id" value="${u.id}">
                                            <button type="submit" class="btn admin-btn admin-btn-secondary">
                                                ${u.active ? 'Désactiver' : 'Activer'}
                                            </button>
                                        </form>

                                        <form method="post" action="${pageContext.request.contextPath}/admin/users" style="margin: 0;"
                                              onsubmit="return confirm('Confirmer la suppression définitive de cet utilisateur ?');">
                                            <input type="hidden" name="action" value="delete">
                                            <input type="hidden" name="id" value="${u.id}">
                                            <button type="submit" class="btn admin-btn" style="background: var(--error);">
                                                Supprimer
                                            </button>
                                        </form>
                                    </div>
                                </td>
                            </tr>
                        </c:forEach>
                    </c:otherwise>
                </c:choose>
                </tbody>
            </table>
        </div>
    </main>
</div>

<jsp:include page="/WEB-INF/views/includes/footer.jsp"/>

</body>
</html>
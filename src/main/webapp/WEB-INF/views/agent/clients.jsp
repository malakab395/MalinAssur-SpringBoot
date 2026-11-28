
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Clients - Malin'Assur</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/contracts.css">
</head>
<body>

<jsp:include page="/WEB-INF/views/includes/navbar.jsp"/>

<div class="app-layout">

    <jsp:include page="/WEB-INF/views/includes/agent/sidebar.jsp"/>

    <main class="app-main">

        <div class="contracts-header">
            <h1>Clients</h1>
            <p>Consultez les informations des clients de Malin'Assur.</p>
        </div>

        <form method="get"
              action="${pageContext.request.contextPath}/agent/clients"
              class="directory-search">

            <input type="search" name="q"
                   aria-label="Rechercher un client"
                   value="<c:out value='${keyword}'/>"
                   placeholder="Rechercher par nom, prénom ou e-mail..."
                   class="admin-input">

            <button type="submit" class="btn admin-btn">
                Rechercher
            </button>

            <a href="${pageContext.request.contextPath}/agent/clients"
               class="btn admin-btn admin-btn-secondary">
                Réinitialiser
            </a>

        </form>

        <div class="admin-table-wrap">

            <table class="admin-table">

                <thead>
                    <tr>
                        <th>ID client</th>
                        <th>Nom complet</th>
                        <th>Adresse e-mail</th>
                        <th>Statut du compte</th>
                    </tr>
                </thead>

                <tbody>

                    <c:choose>

                        <c:when test="${empty clients}">
                            <tr>
                                <td colspan="4" class="directory-empty">
                                    Aucun client à afficher.
                                </td>
                            </tr>
                        </c:when>

                        <c:otherwise>

                            <c:forEach var="client" items="${clients}">
                                <tr>
                                    <td>#<c:out value="${client.id}"/></td>

                                    <td>
                                        <strong>
                                            <c:out value="${client.fullName}"/>
                                        </strong>
                                    </td>

                                    <td>
                                        <c:out value="${client.email}"/>
                                    </td>

                                    <td>
                                        <span class="contract-status ${client.active ? 'status-ACTIF' : 'status-RESILIE'}">
                                            ${client.active ? 'ACTIF' : 'DÉSACTIVÉ'}
                                        </span>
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

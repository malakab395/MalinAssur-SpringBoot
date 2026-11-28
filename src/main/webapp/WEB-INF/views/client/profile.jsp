<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Mon profil - Malin'Assur</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/contracts.css">
</head>
<body>

<jsp:include page="/WEB-INF/views/includes/navbar.jsp"/>

<div class="app-layout">

    <jsp:include page="/WEB-INF/views/includes/client/sidebar.jsp"/>

    <main class="app-main">

        <div class="contracts-header">
            <h1>Mon profil</h1>
            <p>Consultez et gérez vos informations personnelles.</p>
        </div>

        <div class="profile-layout">

            <section class="profile-summary">

                <div class="profile-avatar">
                    <svg width="38" height="38" viewBox="0 0 24 24"
                         fill="none" stroke="currentColor" stroke-width="1.5">
                        <circle cx="12" cy="8" r="4"/>
                        <path d="M4 21v-2a8 8 0 0 1 16 0v2"/>
                    </svg>
                </div>

                <h2>
                    <c:out value="${sessionScope.user.firstName}"/>
                    <c:out value="${sessionScope.user.lastName}"/>
                </h2>

                <p><c:out value="${sessionScope.user.email}"/></p>

                <span class="profile-role">Compte client</span>

            </section>

            <section class="form-panel profile-form">

                <h2>Informations personnelles</h2>
                <p>Maintenez vos coordonnées à jour.</p>

                <c:if test="${not empty error}">
                    <div class="alert alert-error">
                        <c:out value="${error}"/>
                    </div>
                </c:if>

                <c:if test="${not empty success}">
                    <div class="alert alert-success">
                        <c:out value="${success}"/>
                    </div>
                </c:if>

                <form method="post"
                      action="${pageContext.request.contextPath}/client/profile">

                    <div class="profile-fields">

                        <div class="field">
                            <label for="firstName">Prénom</label>
                            <input type="text" id="firstName"
                                   name="firstName" required maxlength="100"
                                   value="<c:out value='${sessionScope.user.firstName}'/>">
                        </div>

                        <div class="field">
                            <label for="lastName">Nom</label>
                            <input type="text" id="lastName"
                                   name="lastName" required maxlength="100"
                                   value="<c:out value='${sessionScope.user.lastName}'/>">
                        </div>

                    </div>

                    <div class="field">
                        <label for="email">Adresse e-mail</label>
                        <input type="email" id="email"
                               name="email" required maxlength="255"
                               value="<c:out value='${sessionScope.user.email}'/>">
                    </div>

                    <div class="profile-actions">
                        <button type="submit" class="btn">
                            Enregistrer les modifications
                        </button>
                    </div>

                </form>

            </section>

        </div>

    </main>

</div>

<jsp:include page="/WEB-INF/views/includes/footer.jsp"/>

</body>
</html>

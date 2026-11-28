
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="../includes/header.jsp" %>
<%@ include file="../includes/navbar.jsp" %>

<div class="app-layout">

    <%@ include file="../includes/admin/sidebar.jsp" %>

    <main class="app-main">

        <div class="contracts-header">
            <h1>Sinistres</h1>
            <p>Consultez l'ensemble des déclarations et suivez leur état de traitement.</p>
        </div>

        <c:if test="${not empty error}">
            <div class="alert alert-error">
                <c:out value="${error}"/>
            </div>
        </c:if>

        <div class="filter-bar">

            <a href="${pageContext.request.contextPath}/admin/claims"
               class="filter-pill ${empty selectedStatus ? 'active' : ''}">
                Tous
            </a>

            <c:forEach var="st" items="${statuses}">
                <a href="${pageContext.request.contextPath}/admin/claims?status=${st}"
                   class="filter-pill ${selectedStatus == st.name() ? 'active' : ''}">
                    <c:out value="${st}"/>
                </a>
            </c:forEach>

        </div>

        <jsp:include page="/WEB-INF/views/includes/claims/claim-table.jsp">
            <jsp:param name="canProcess" value="false"/>
        </jsp:include>

    </main>

</div>

<%@ include file="../includes/footer.jsp" %>

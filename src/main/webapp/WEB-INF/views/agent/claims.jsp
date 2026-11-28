
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="../includes/header.jsp" %>
<%@ include file="../includes/navbar.jsp" %>

<div class="app-layout">

    <%@ include file="../includes/agent/sidebar.jsp" %>

    <main class="app-main">

        <div class="contracts-header">
            <h1>Instruction des sinistres</h1>
            <p>Analysez les déclarations, vérifiez les pièces justificatives et statuez sur l'indemnisation.</p>
        </div>

        <div class="filter-bar">

            <a href="${pageContext.request.contextPath}/agent/claims"
               class="filter-pill ${empty selectedStatus ? 'active' : ''}">
                Tous
            </a>

            <c:forEach var="st" items="${statuses}">
                <a href="${pageContext.request.contextPath}/agent/claims?status=${st}"
                   class="filter-pill ${selectedStatus == st.name() ? 'active' : ''}">
                    <c:out value="${st}"/>
                </a>
            </c:forEach>

        </div>

        <jsp:include page="/WEB-INF/views/includes/claims/claim-table.jsp">
            <jsp:param name="canProcess" value="true"/>
        </jsp:include>

    </main>

</div>

<%@ include file="../includes/footer.jsp" %>

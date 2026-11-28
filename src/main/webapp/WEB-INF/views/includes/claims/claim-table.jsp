
<%@ page pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<div class="admin-table-wrap">

    <table class="admin-table">

        <thead>
            <tr>
                <th>Numéro</th>
                <th>Contrat</th>
                <th>Type</th>
                <th>Date incident</th>
                <th>Estimation</th>
                <th>Indemnité</th>
                <th>Statut</th>

                <c:if test="${param.canProcess eq 'true'}">
                    <th>Action</th>
                </c:if>
            </tr>
        </thead>

        <tbody>

            <c:if test="${empty claims}">
                <tr>
                    <td colspan="${param.canProcess eq 'true' ? 8 : 7}"
                        class="directory-empty">
                        Aucun sinistre à afficher.
                    </td>
                </tr>
            </c:if>

            <c:forEach var="claim" items="${claims}">

                <tr>
                    <td>
                        <strong>
                            <c:out value="${claim.claimNumber}"/>
                        </strong>
                    </td>

                    <td>
                        <c:out value="${claim.contract.contractNumber}"/>
                    </td>

                    <td>
                        <c:out value="${claim.claimType}"/>
                    </td>

                    <td>
                        <c:out value="${claim.incidentDate}"/>
                    </td>

                    <td>
                        <c:choose>
                            <c:when test="${not empty claim.estimatedAmount}">
                                <c:out value="${claim.estimatedAmount}"/> €
                            </c:when>
                            <c:otherwise>—</c:otherwise>
                        </c:choose>
                    </td>

                    <td>
                        <c:choose>
                            <c:when test="${not empty claim.indemnityAmount}">
                                <c:out value="${claim.indemnityAmount}"/> €
                            </c:when>
                            <c:otherwise>—</c:otherwise>
                        </c:choose>
                    </td>

                    <td>
                        <span class="badge badge-${claim.status}">
                            <c:out value="${claim.status}"/>
                        </span>
                    </td>

                    <c:if test="${param.canProcess eq 'true'}">
                        <td>
                            <a href="${pageContext.request.contextPath}/agent/claims?id=${claim.id}"
                               class="btn admin-btn">
                                Instruire
                            </a>
                        </td>
                    </c:if>

                </tr>

            </c:forEach>

        </tbody>

    </table>

</div>

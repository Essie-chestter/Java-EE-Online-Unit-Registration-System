<%@ include file="header.jspf" %>
<section class="card">
    <h1>Registration summary</h1>
    <p class="sub">Semester <c:out value="${selection.semester}"/>. Check your units, then confirm.</p>
    <c:choose>
        <c:when test="${empty units}">
            <p>You have not selected any units yet.</p>
        </c:when>
        <c:otherwise>
            <table>
                <thead><tr><th>Code</th><th>Title</th><th>Credits</th></tr></thead>
                <tbody>
                <c:forEach var="u" items="${units}">
                    <tr><td><c:out value="${u.code}"/></td><td><c:out value="${u.title}"/></td><td>${u.creditHours}</td></tr>
                </c:forEach>
                </tbody>
                <tfoot><tr><th colspan="2">${selection.count} units</th><th>${totalCredits}</th></tr></tfoot>
            </table>
            <form method="post" action="${pageContext.request.contextPath}/student/summary">
                <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                <button type="submit">Confirm registration</button>
            </form>
        </c:otherwise>
    </c:choose>
    <p class="actions"><a href="${pageContext.request.contextPath}/student/units">Back to units</a></p>
</section>
<%@ include file="footer.jspf" %>

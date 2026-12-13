<%@ include file="header.jspf" %>
<section class="card">
    <h1>Registration confirmed</h1>
    <p class="sub">Semester <c:out value="${registration.semester}"/>.
        Confirmed on <c:out value="${registration.confirmedAt.toLocalDate()}"/>
        at <c:out value="${registration.confirmedAt.toLocalTime().withNano(0)}"/>.</p>
    <table>
        <thead><tr><th>Code</th><th>Title</th><th>Credits</th></tr></thead>
        <tbody>
        <c:forEach var="u" items="${registration.units}">
            <tr><td><c:out value="${u.code}"/></td><td><c:out value="${u.title}"/></td><td>${u.creditHours}</td></tr>
        </c:forEach>
        </tbody>
        <tfoot><tr><th colspan="2">${registration.units.size()} units</th><th>${registration.totalCredits}</th></tr></tfoot>
    </table>
</section>
<%@ include file="footer.jspf" %>

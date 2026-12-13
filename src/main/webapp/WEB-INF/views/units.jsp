<%@ include file="header.jspf" %>
<section class="card">
    <h1>Available units</h1>
    <p class="sub">Semester <c:out value="${selection.semester}"/>.
        Selected <strong>${selection.count}</strong> of ${selection.maxUnits} units.</p>
    <table>
        <thead><tr><th>Code</th><th>Title</th><th>Credits</th><th></th></tr></thead>
        <tbody>
        <c:forEach var="u" items="${units}">
            <tr class="${selection.contains(u.code) ? 'picked' : ''}">
                <td><c:out value="${u.code}"/></td>
                <td><c:out value="${u.title}"/></td>
                <td>${u.creditHours}</td>
                <td>
                    <form method="post" action="${pageContext.request.contextPath}/student/units" class="inline">
                        <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                        <input type="hidden" name="unitCode" value="<c:out value='${u.code}'/>">
                        <c:choose>
                            <c:when test="${selection.contains(u.code)}">
                                <button name="action" value="remove" class="secondary">Remove</button>
                            </c:when>
                            <c:otherwise>
                                <button name="action" value="add">Add</button>
                            </c:otherwise>
                        </c:choose>
                    </form>
                </td>
            </tr>
        </c:forEach>
        </tbody>
    </table>
    <p class="actions">
        <a class="button" href="${pageContext.request.contextPath}/student/summary">Review selection</a>
    </p>
</section>
<%@ include file="footer.jspf" %>

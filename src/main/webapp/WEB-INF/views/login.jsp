<%@ include file="header.jspf" %>
<section class="card narrow">
    <h1>Student login</h1>
    <c:if test="${param.loggedOut == 'true'}"><p class="msg ok">You have been logged out.</p></c:if>
    <form method="post" action="${pageContext.request.contextPath}/login" autocomplete="off">
        <label for="regNo">Registration number</label>
        <input id="regNo" name="regNo" required maxlength="20" pattern="[A-Za-z0-9/\-]{5,20}"
               placeholder="BIT/001/2024" value="<c:out value='${regNo}'/>">
        <label for="password">Password</label>
        <input id="password" name="password" type="password" required maxlength="100">
        <button type="submit">Log in</button>
    </form>
</section>
<%@ include file="footer.jspf" %>

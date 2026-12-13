<%@ page isErrorPage="true" %>
<%@ include file="header.jspf" %>
<section class="card narrow">
    <h1>Something went wrong</h1>
    <p>The page could not be shown (error ${pageContext.errorData.statusCode}).</p>
    <p><a href="${pageContext.request.contextPath}/login">Return to the start</a></p>
</section>
<%@ include file="footer.jspf" %>

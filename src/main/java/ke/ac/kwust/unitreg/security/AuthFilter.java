package ke.ac.kwust.unitreg.security;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import ke.ac.kwust.unitreg.web.Redirects;

/**
 * Guards every /student/* URL: only a logged-in student gets through, and every POST
 * must carry the CSRF token issued at login.
 */
@WebFilter("/student/*")
public class AuthFilter implements Filter {

    public static final String STUDENT_ID = "studentId";
    public static final String CSRF_TOKEN = "csrfToken";

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        HttpSession session = req.getSession(false);

        if (session == null || session.getAttribute(STUDENT_ID) == null) {
            Redirects.to(resp, req.getContextPath() + "/login");
            return;
        }
        if ("POST".equalsIgnoreCase(req.getMethod())) {
            String token = req.getParameter(CSRF_TOKEN);
            if (token == null || !token.equals(session.getAttribute(CSRF_TOKEN))) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid form token.");
                return;
            }
        }
        resp.setHeader("Cache-Control", "no-store");   // pages are not cached after logout
        chain.doFilter(request, response);
    }
}

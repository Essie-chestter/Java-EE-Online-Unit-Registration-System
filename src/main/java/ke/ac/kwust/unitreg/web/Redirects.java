package ke.ac.kwust.unitreg.web;

import jakarta.servlet.http.HttpServletResponse;

/**
 * Sends a redirect with a path-only Location header (for example /unitreg/login).
 * sendRedirect() would turn it into an absolute URL built from the Host header, which
 * points at the wrong address when the app runs behind a proxy such as GitHub Codespaces.
 */
public final class Redirects {

    private Redirects() { }

    public static void to(HttpServletResponse resp, String path) {
        resp.setStatus(HttpServletResponse.SC_FOUND);
        resp.setHeader("Location", path);
    }
}

package ke.ac.kwust.unitreg.web;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/** Under /student/* so the AuthFilter checks the CSRF token before logging out. */
@WebServlet("/student/logout")
public class LogoutServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        if (session != null) {
            session.invalidate();                  // also discards the session-scoped UnitSelection
        }
        Redirects.to(resp, req.getContextPath() + "/login?loggedOut=true");
    }
}

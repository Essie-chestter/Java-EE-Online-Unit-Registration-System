package ke.ac.kwust.unitreg.web;

import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Optional;
import java.util.UUID;
import ke.ac.kwust.unitreg.entity.Student;
import ke.ac.kwust.unitreg.security.AuthFilter;
import ke.ac.kwust.unitreg.service.AuthService;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private static final String REG_NO_PATTERN = "[A-Za-z0-9/\\-]{5,20}";

    @Inject
    private AuthService authService;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session != null && session.getAttribute(AuthFilter.STUDENT_ID) != null) {
            Redirects.to(resp, req.getContextPath() + "/student/units");
            return;
        }
        req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String regNo = req.getParameter("regNo");
        String password = req.getParameter("password");

        if (regNo == null || !regNo.trim().matches(REG_NO_PATTERN)
                || password == null || password.isBlank() || password.length() > 100) {
            showError(req, resp, "Enter a valid registration number and password.");
            return;
        }

        Optional<Student> student = authService.authenticate(regNo.trim().toUpperCase(), password);
        if (student.isEmpty()) {
            showError(req, resp, "Invalid registration number or password.");
            return;
        }

        HttpSession old = req.getSession(false);
        if (old != null) {
            old.invalidate();                      // new session ID after login: stops session fixation
        }
        HttpSession session = req.getSession(true);
        session.setAttribute(AuthFilter.STUDENT_ID, student.get().getId());
        session.setAttribute("studentName", student.get().getFullName());
        session.setAttribute("regNo", student.get().getRegNo());
        session.setAttribute(AuthFilter.CSRF_TOKEN, UUID.randomUUID().toString());
        Redirects.to(resp, req.getContextPath() + "/student/units");
    }

    private void showError(HttpServletRequest req, HttpServletResponse resp, String message)
            throws ServletException, IOException {
        req.setAttribute("error", message);
        req.setAttribute("regNo", req.getParameter("regNo"));
        req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
    }
}

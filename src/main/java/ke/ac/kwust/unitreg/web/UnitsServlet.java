package ke.ac.kwust.unitreg.web;

import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import ke.ac.kwust.unitreg.security.AuthFilter;
import ke.ac.kwust.unitreg.service.RegistrationException;
import ke.ac.kwust.unitreg.service.RegistrationService;
import ke.ac.kwust.unitreg.service.UnitSelection;

/** Lists the units on offer and adds or removes units from the session selection. */
@WebServlet("/student/units")
public class UnitsServlet extends HttpServlet {

    @Inject
    private RegistrationService registrationService;

    @Inject
    private UnitSelection selection;   // session-scoped: one per logged-in student

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Long studentId = (Long) req.getSession().getAttribute(AuthFilter.STUDENT_ID);
        if (registrationService.existingRegistration(studentId, selection.getSemester()).isPresent()) {
            Redirects.to(resp, req.getContextPath() + "/student/summary");
            return;
        }
        req.setAttribute("units", registrationService.availableUnits(selection.getSemester()));
        req.setAttribute("selection", selection);
        Flash.moveToRequest(req);
        req.getRequestDispatcher("/WEB-INF/views/units.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession();
        Long studentId = (Long) session.getAttribute(AuthFilter.STUDENT_ID);
        String action = req.getParameter("action");
        String code = req.getParameter("unitCode");
        try {
            if ("add".equals(action)) {
                registrationService.addToSelection(studentId, selection, code);
                Flash.success(session, "Added " + code + ".");
            } else if ("remove".equals(action)) {
                registrationService.removeFromSelection(selection, code);
                Flash.success(session, "Removed " + code + ".");
            } else {
                Flash.error(session, "Unknown action.");
            }
        } catch (RegistrationException e) {
            Flash.error(session, e.getMessage());
        }
        Redirects.to(resp, req.getContextPath() + "/student/units");   // Post-Redirect-Get
    }
}

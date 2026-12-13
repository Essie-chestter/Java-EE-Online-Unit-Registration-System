package ke.ac.kwust.unitreg.web;

import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import ke.ac.kwust.unitreg.entity.Registration;
import ke.ac.kwust.unitreg.entity.Unit;
import ke.ac.kwust.unitreg.security.AuthFilter;
import ke.ac.kwust.unitreg.service.RegistrationException;
import ke.ac.kwust.unitreg.service.RegistrationService;
import ke.ac.kwust.unitreg.service.UnitSelection;

/** Shows the selection for review (GET) and confirms it (POST). */
@WebServlet("/student/summary")
public class SummaryServlet extends HttpServlet {

    @Inject
    private RegistrationService registrationService;

    @Inject
    private UnitSelection selection;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Long studentId = (Long) req.getSession().getAttribute(AuthFilter.STUDENT_ID);

        Optional<Registration> existing =
                registrationService.existingRegistration(studentId, selection.getSemester());
        if (existing.isPresent()) {
            req.setAttribute("registration", existing.get());
            Flash.moveToRequest(req);
            req.getRequestDispatcher("/WEB-INF/views/confirmed.jsp").forward(req, resp);
            return;
        }

        List<Unit> units = registrationService.selectedUnits(selection);
        req.setAttribute("units", units);
        req.setAttribute("totalCredits", units.stream().mapToInt(Unit::getCreditHours).sum());
        req.setAttribute("selection", selection);
        Flash.moveToRequest(req);
        req.getRequestDispatcher("/WEB-INF/views/summary.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Long studentId = (Long) req.getSession().getAttribute(AuthFilter.STUDENT_ID);
        try {
            registrationService.confirm(studentId, selection);
            selection.clear();
            Flash.success(req.getSession(), "Your registration has been confirmed.");
        } catch (RegistrationException e) {
            Flash.error(req.getSession(), e.getMessage());
        } catch (RuntimeException e) {
            // e.g. the unique constraint fired because the same student confirmed in two tabs
            Flash.error(req.getSession(), "Registration could not be saved. Please try again.");
        }
        Redirects.to(resp, req.getContextPath() + "/student/summary");
    }
}

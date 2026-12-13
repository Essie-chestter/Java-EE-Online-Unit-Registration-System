package ke.ac.kwust.unitreg.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/** One-time messages that survive a redirect (Post-Redirect-Get). */
final class Flash {

    private Flash() { }

    static void success(HttpSession session, String message) {
        session.setAttribute("flashSuccess", message);
    }

    static void error(HttpSession session, String message) {
        session.setAttribute("flashError", message);
    }

    static void moveToRequest(HttpServletRequest req) {
        HttpSession session = req.getSession();
        for (String key : new String[] {"flashSuccess", "flashError"}) {
            Object value = session.getAttribute(key);
            if (value != null) {
                req.setAttribute(key, value);
                session.removeAttribute(key);
            }
        }
    }
}

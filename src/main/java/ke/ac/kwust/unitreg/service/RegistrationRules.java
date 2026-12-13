package ke.ac.kwust.unitreg.service;

import java.util.Collection;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/** Pure business rules: no container needed, so they are easy to unit-test. */
public final class RegistrationRules {
    public static final int MAX_UNITS = 8;

    private RegistrationRules() { }

    public static String normalise(String code) {
        if (code == null || !code.trim().matches("[A-Za-z]{3,4}\\s?\\d{3,4}")) {
            throw new RegistrationException("Invalid unit code.");
        }
        return code.trim().replace(" ", "").toUpperCase(Locale.ROOT);
    }

    public static void checkCanAdd(Collection<String> selected, String newCode) {
        String code = normalise(newCode);
        if (selected.contains(code)) {
            throw new RegistrationException("Unit " + code + " is already selected.");
        }
        if (selected.size() >= MAX_UNITS) {
            throw new RegistrationException("You cannot register for more than " + MAX_UNITS + " units.");
        }
    }

    public static void checkCanConfirm(Collection<String> selected) {
        if (selected.isEmpty()) {
            throw new RegistrationException("Select at least one unit before confirming.");
        }
        if (selected.size() > MAX_UNITS) {
            throw new RegistrationException("You cannot register for more than " + MAX_UNITS + " units.");
        }
        Set<String> unique = new HashSet<>(selected);
        if (unique.size() != selected.size()) {
            throw new RegistrationException("Duplicate units are not allowed.");
        }
    }
}

package ke.ac.kwust.unitreg.service;

import jakarta.enterprise.context.SessionScoped;
import java.io.Serializable;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * The units a student has picked but not yet confirmed.
 * CDI stores one instance per HttpSession, so the selection survives page changes
 * and is discarded when the session ends without confirmation.
 */
@SessionScoped
public class UnitSelection implements Serializable {

    private static final long serialVersionUID = 1L;
    public static final String CURRENT_SEMESTER = "2026/2027-S1";

    private final Set<String> unitCodes = new LinkedHashSet<>();

    public Set<String> getUnitCodes() { return Collections.unmodifiableSet(unitCodes); }
    public int getCount() { return unitCodes.size(); }
    public int getMaxUnits() { return RegistrationRules.MAX_UNITS; }
    public String getSemester() { return CURRENT_SEMESTER; }
    public boolean contains(String code) { return unitCodes.contains(code); }

    void add(String code) { unitCodes.add(code); }          // only the service may add
    void remove(String code) { unitCodes.remove(code); }
    public void clear() { unitCodes.clear(); }
}

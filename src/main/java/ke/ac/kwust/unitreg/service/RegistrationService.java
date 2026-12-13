package ke.ac.kwust.unitreg.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import ke.ac.kwust.unitreg.entity.Registration;
import ke.ac.kwust.unitreg.entity.Student;
import ke.ac.kwust.unitreg.entity.Unit;
import ke.ac.kwust.unitreg.repository.RegistrationRepository;
import ke.ac.kwust.unitreg.repository.StudentRepository;
import ke.ac.kwust.unitreg.repository.UnitRepository;

/** Business tier: every registration rule passes through this class. */
@ApplicationScoped
public class RegistrationService {

    @Inject
    private UnitRepository unitRepository;

    @Inject
    private StudentRepository studentRepository;

    @Inject
    private RegistrationRepository registrationRepository;

    public List<Unit> availableUnits(String semester) {
        return unitRepository.findBySemester(semester);
    }

    public void addToSelection(Long studentId, UnitSelection selection, String rawCode) {
        if (registrationRepository.exists(studentId, selection.getSemester())) {
            throw new RegistrationException("You have already registered for this semester.");
        }
        String code = RegistrationRules.normalise(rawCode);
        RegistrationRules.checkCanAdd(selection.getUnitCodes(), code);   // 8-unit limit + duplicate check
        unitRepository.findByCode(code, selection.getSemester())
                      .orElseThrow(() -> new RegistrationException("Unit " + code + " is not offered this semester."));
        selection.add(code);
    }

    public void removeFromSelection(UnitSelection selection, String rawCode) {
        selection.remove(RegistrationRules.normalise(rawCode));
    }

    public List<Unit> selectedUnits(UnitSelection selection) {
        return unitRepository.findByCodes(selection.getUnitCodes(), selection.getSemester());
    }

    public Optional<Registration> existingRegistration(Long studentId, String semester) {
        return registrationRepository.find(studentId, semester);
    }

    /**
     * Confirms the selection. Runs in one JTA transaction: either the registration and all its
     * units are stored, or nothing is.
     */
    @Transactional
    public Registration confirm(Long studentId, UnitSelection selection) {
        if (studentId == null) {
            throw new RegistrationException("Please log in.");
        }
        List<String> codes = new ArrayList<>(selection.getUnitCodes());
        RegistrationRules.checkCanConfirm(codes);                         // checked again on the server

        if (registrationRepository.exists(studentId, selection.getSemester())) {
            throw new RegistrationException("You have already registered for this semester.");
        }
        List<Unit> units = unitRepository.findByCodes(codes, selection.getSemester());
        if (units.size() != codes.size()) {
            throw new RegistrationException("One or more selected units are no longer offered.");
        }
        Student student = studentRepository.getReference(studentId);
        Registration registration = new Registration(student, selection.getSemester(), units);
        registrationRepository.save(registration);
        return registration;
    }
}

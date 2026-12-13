package ke.ac.kwust.unitreg.config;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.Initialized;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.logging.Logger;
import ke.ac.kwust.unitreg.entity.Student;
import ke.ac.kwust.unitreg.entity.Unit;
import ke.ac.kwust.unitreg.repository.StudentRepository;
import ke.ac.kwust.unitreg.repository.UnitRepository;
import ke.ac.kwust.unitreg.security.PasswordHasher;
import ke.ac.kwust.unitreg.service.UnitSelection;

/** Inserts demo students and units the first time the application starts on an empty database. */
@ApplicationScoped
public class DataSeeder {

    private static final Logger LOG = Logger.getLogger(DataSeeder.class.getName());
    public static final String DEMO_PASSWORD = "Student@2026";

    @Inject
    private StudentRepository studentRepository;

    @Inject
    private UnitRepository unitRepository;

    @Transactional
    public void seed(@Observes @Initialized(ApplicationScoped.class) Object event) {
        if (studentRepository.count() == 0) {
            String hash = PasswordHasher.hash(DEMO_PASSWORD.toCharArray());
            studentRepository.save(new Student("BIT/001/2024", "Esther Maina", hash));
            studentRepository.save(new Student("BIT/002/2024", "Brian Otieno", hash));
            LOG.info("Seeded demo students BIT/001/2024 and BIT/002/2024");
        }
        if (unitRepository.count() == 0) {
            String sem = UnitSelection.CURRENT_SEMESTER;
            String[][] units = {
                {"BIT2101", "Object Oriented Programming II", "3"},
                {"BIT2102", "Database Systems II", "3"},
                {"BIT2103", "Web Application Development", "3"},
                {"BIT2104", "Computer Networks", "3"},
                {"BIT2105", "Operating Systems", "3"},
                {"BIT2106", "Software Engineering", "3"},
                {"BIT2107", "Data Structures and Algorithms", "3"},
                {"BIT2108", "Enterprise Java (Jakarta EE)", "3"},
                {"BIT2109", "Information Security", "3"},
                {"BIT2110", "Human Computer Interaction", "2"},
                {"BCS2111", "Discrete Mathematics", "3"},
                {"BIT2112", "Research Methods", "2"},
            };
            for (String[] u : units) {
                unitRepository.save(new Unit(u[0], u[1], Integer.parseInt(u[2]), sem));
            }
            LOG.info("Seeded " + units.length + " units for " + sem);
        }
    }
}

package ke.ac.kwust.unitreg.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.Optional;
import ke.ac.kwust.unitreg.entity.Registration;

@ApplicationScoped
public class RegistrationRepository {

    @PersistenceContext(unitName = "unitregPU")
    private EntityManager em;

    /** Inserts the registration row and one registration_units row per unit when the transaction commits. */
    public void save(Registration registration) {
        em.persist(registration);
    }

    public boolean exists(Long studentId, String semester) {
        return em.createQuery("SELECT COUNT(r) FROM Registration r "
                            + "WHERE r.student.id = :sid AND r.semester = :sem", Long.class)
                 .setParameter("sid", studentId)
                 .setParameter("sem", semester)
                 .getSingleResult() > 0;
    }

    /** Loads a student's own registration, with its units, for display. */
    public Optional<Registration> find(Long studentId, String semester) {
        return em.createQuery("SELECT DISTINCT r FROM Registration r JOIN FETCH r.units "
                            + "WHERE r.student.id = :sid AND r.semester = :sem", Registration.class)
                 .setParameter("sid", studentId)
                 .setParameter("sem", semester)
                 .getResultStream()
                 .findFirst();
    }
}

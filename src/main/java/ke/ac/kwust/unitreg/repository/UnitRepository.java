package ke.ac.kwust.unitreg.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import ke.ac.kwust.unitreg.entity.Unit;

@ApplicationScoped
public class UnitRepository {

    @PersistenceContext(unitName = "unitregPU")
    private EntityManager em;

    public List<Unit> findBySemester(String semester) {
        return em.createQuery("SELECT u FROM Unit u WHERE u.semester = :sem ORDER BY u.code", Unit.class)
                 .setParameter("sem", semester)
                 .getResultList();
    }

    public Optional<Unit> findByCode(String code, String semester) {
        return em.createQuery("SELECT u FROM Unit u WHERE u.code = :code AND u.semester = :sem", Unit.class)
                 .setParameter("code", code)
                 .setParameter("sem", semester)
                 .getResultStream()
                 .findFirst();
    }

    public List<Unit> findByCodes(Collection<String> codes, String semester) {
        if (codes.isEmpty()) {
            return List.of();
        }
        return em.createQuery("SELECT u FROM Unit u WHERE u.code IN :codes AND u.semester = :sem ORDER BY u.code",
                              Unit.class)
                 .setParameter("codes", codes)
                 .setParameter("sem", semester)
                 .getResultList();
    }

    public long count() {
        return em.createQuery("SELECT COUNT(u) FROM Unit u", Long.class).getSingleResult();
    }

    public void save(Unit unit) {
        em.persist(unit);
    }
}

package ke.ac.kwust.unitreg.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.Optional;
import ke.ac.kwust.unitreg.entity.Student;

@ApplicationScoped
public class StudentRepository {

    @PersistenceContext(unitName = "unitregPU")
    private EntityManager em;

    public Optional<Student> findByRegNo(String regNo) {
        // Named parameter: the value is bound, never concatenated into the query (SQL injection safe).
        return em.createQuery("SELECT s FROM Student s WHERE s.regNo = :regNo", Student.class)
                 .setParameter("regNo", regNo)
                 .getResultStream()
                 .findFirst();
    }

    public Student getReference(Long id) {
        return em.getReference(Student.class, id);
    }

    public long count() {
        return em.createQuery("SELECT COUNT(s) FROM Student s", Long.class).getSingleResult();
    }

    public void save(Student student) {
        em.persist(student);
    }
}

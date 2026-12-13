package ke.ac.kwust.unitreg.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.Optional;
import ke.ac.kwust.unitreg.entity.Student;
import ke.ac.kwust.unitreg.repository.StudentRepository;
import ke.ac.kwust.unitreg.security.PasswordHasher;

@ApplicationScoped
public class AuthService {

    /** Used when the reg. number is unknown, so a wrong user takes as long as a wrong password. */
    private static final String DUMMY_HASH = PasswordHasher.hash("dummy-password".toCharArray());

    @Inject
    private StudentRepository studentRepository;

    public Optional<Student> authenticate(String regNo, String password) {
        Optional<Student> student = studentRepository.findByRegNo(regNo);
        String hash = student.map(Student::getPasswordHash).orElse(DUMMY_HASH);
        boolean ok = PasswordHasher.verify(password.toCharArray(), hash);
        return ok ? student : Optional.empty();
    }
}

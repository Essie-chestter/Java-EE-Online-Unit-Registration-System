package ke.ac.kwust.unitreg.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "students")
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 20)
    @Column(name = "reg_no", nullable = false, unique = true, length = 20)
    private String regNo;

    @NotBlank
    @Size(max = 100)
    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    /** PBKDF2 hash in the form iterations:salt:hash. Never the plain password. */
    @NotBlank
    @Column(name = "password_hash", nullable = false, length = 200)
    private String passwordHash;

    @OneToMany(mappedBy = "student")
    private List<Registration> registrations = new ArrayList<>();

    protected Student() { }

    public Student(String regNo, String fullName, String passwordHash) {
        this.regNo = regNo;
        this.fullName = fullName;
        this.passwordHash = passwordHash;
    }

    public Long getId() { return id; }
    public String getRegNo() { return regNo; }
    public String getFullName() { return fullName; }
    public String getPasswordHash() { return passwordHash; }
    public List<Registration> getRegistrations() { return registrations; }
}

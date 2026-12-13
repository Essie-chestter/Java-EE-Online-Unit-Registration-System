package ke.ac.kwust.unitreg.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;

/** A confirmed registration: one per student per semester, holding 1 to 8 units. */
@Entity
@Table(name = "registrations",
       uniqueConstraints = @UniqueConstraint(columnNames = {"student_id", "semester"}))
public class Registration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @Column(nullable = false, length = 15)
    private String semester;

    @Column(name = "confirmed_at", nullable = false)
    private LocalDateTime confirmedAt;

    /** A Set cannot hold the same unit twice; the join table's primary key enforces it in the database too. */
    @Size(min = 1, max = 8)
    @ManyToMany
    @JoinTable(name = "registration_units",
               joinColumns = @JoinColumn(name = "registration_id"),
               inverseJoinColumns = @JoinColumn(name = "unit_id"))
    @OrderBy("code ASC")
    private Set<Unit> units = new LinkedHashSet<>();

    protected Registration() { }   // required by JPA

    public Registration(Student student, String semester, Collection<Unit> units) {
        this.student = student;
        this.semester = semester;
        this.units.addAll(units);
        this.confirmedAt = LocalDateTime.now();
    }

    public int getTotalCredits() {
        return units.stream().mapToInt(Unit::getCreditHours).sum();
    }

    public Long getId() { return id; }
    public Student getStudent() { return student; }
    public String getSemester() { return semester; }
    public LocalDateTime getConfirmedAt() { return confirmedAt; }
    public Set<Unit> getUnits() { return units; }
}

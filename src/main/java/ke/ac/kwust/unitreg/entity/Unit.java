package ke.ac.kwust.unitreg.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

@Entity
@Table(name = "units",
       uniqueConstraints = @UniqueConstraint(columnNames = {"code", "semester"}))
public class Unit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Pattern(regexp = "[A-Z]{3,4}\\d{3,4}")
    @Column(nullable = false, length = 10)
    private String code;

    @NotBlank
    @Column(nullable = false, length = 120)
    private String title;

    @Min(1)
    @Max(6)
    @Column(name = "credit_hours", nullable = false)
    private int creditHours;

    @NotBlank
    @Column(nullable = false, length = 15)
    private String semester;

    protected Unit() { }

    public Unit(String code, String title, int creditHours, String semester) {
        this.code = code;
        this.title = title;
        this.creditHours = creditHours;
        this.semester = semester;
    }

    public Long getId() { return id; }
    public String getCode() { return code; }
    public String getTitle() { return title; }
    public int getCreditHours() { return creditHours; }
    public String getSemester() { return semester; }
}

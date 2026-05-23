package bf.backend.employee_service.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "visa_status")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class VisaStatus {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @Enumerated(EnumType.STRING)
    @Column(name = "visa_type", nullable = false, length = 50)
    private VisaType visaType;

    @Column(name = "visa_type_other", length = 100)
    private String visaTypeOther;

    @Column(name = "active_flag", nullable = false)
    private Boolean activeFlag = true;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @UpdateTimestamp
    @Column(name = "last_modification_date", nullable = false)
    private LocalDateTime lastModificationDate;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof VisaStatus other)) return false;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return id == null ? 0 : id.hashCode();
    }

    @Override
    public String toString() {
        return "VisaStatus{id=" + id
                + ", visaType=" + visaType
                + ", activeFlag=" + activeFlag
                + ", startDate=" + startDate
                + ", endDate=" + endDate
                + '}';
    }
}

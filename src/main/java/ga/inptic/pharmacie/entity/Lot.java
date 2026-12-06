package ga.inptic.pharmacie.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Entity
@Table(name = "lot")
@Getter @Setter @NoArgsConstructor
public class Lot {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String numero;

    @ManyToOne(optional = false)
    @JoinColumn(name = "medicament_id")
    private Medicament medicament;

    @Column(name = "date_peremption", nullable = false)
    private LocalDate datePeremption;

    @Column(nullable = false)
    private int quantite;

    @Transient
    public boolean isPerime() {
        return datePeremption.isBefore(LocalDate.now());
    }

    @Transient
    public long getJoursRestants() {
        return ChronoUnit.DAYS.between(LocalDate.now(), datePeremption);
    }
}

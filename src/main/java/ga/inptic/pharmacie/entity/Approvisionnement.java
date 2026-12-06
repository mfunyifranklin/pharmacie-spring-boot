package ga.inptic.pharmacie.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "approvisionnement")
@Getter @Setter @NoArgsConstructor
public class Approvisionnement {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "fournisseur_id")
    private Fournisseur fournisseur;

    @ManyToOne(optional = false)
    @JoinColumn(name = "medicament_id")
    private Medicament medicament;

    @Column(name = "numero_lot", nullable = false, length = 50)
    private String numeroLot;

    @Column(nullable = false)
    private int quantite;

    @Column(name = "date_peremption", nullable = false)
    private LocalDate datePeremption;

    @Column(name = "date_approvisionnement", nullable = false)
    private LocalDate dateApprovisionnement;
}

package ga.inptic.pharmacie.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "vente")
@Getter @Setter @NoArgsConstructor
public class Vente {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "date_vente", nullable = false)
    private LocalDateTime dateVente;

    @ManyToOne(optional = false)
    @JoinColumn(name = "vendeur_id")
    private Utilisateur vendeur;

    @Column(name = "numero_ordonnance", length = 50)
    private String numeroOrdonnance;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal total = BigDecimal.ZERO;

    @OneToMany(mappedBy = "vente", cascade = CascadeType.ALL)
    private List<LigneVente> lignes = new ArrayList<>();
}

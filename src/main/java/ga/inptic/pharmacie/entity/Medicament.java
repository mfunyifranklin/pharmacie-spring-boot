package ga.inptic.pharmacie.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "medicament")
@Getter @Setter @NoArgsConstructor
public class Medicament {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "La DCI est obligatoire")
    @Column(nullable = false)
    private String dci;

    @NotBlank(message = "Le nom commercial est obligatoire")
    @Column(nullable = false)
    private String nom;

    @NotBlank(message = "La forme est obligatoire (comprimé, sirop, etc.)")
    @Column(nullable = false, length = 50)
    private String forme;

    @NotNull(message = "Le prix est obligatoire")
    @DecimalMin(value = "0.0", inclusive = false, message = "Le prix doit être supérieur à 0")
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal prix;

    @Min(value = 0, message = "Le stock minimum ne peut pas être négatif")
    @Column(name = "stock_minimum", nullable = false)
    private int stockMinimum;

    @Column(name = "sur_ordonnance", nullable = false)
    private boolean surOrdonnance;
}

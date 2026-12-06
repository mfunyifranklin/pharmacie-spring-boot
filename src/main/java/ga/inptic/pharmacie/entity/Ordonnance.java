package ga.inptic.pharmacie.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Entity
@Table(name = "ordonnance")
@Getter @Setter @NoArgsConstructor
public class Ordonnance {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le numéro d'ordonnance est obligatoire")
    @Column(nullable = false, unique = true, length = 50)
    private String numero;

    @NotBlank(message = "Le nom du patient est obligatoire")
    @Column(nullable = false)
    private String patient;

    @NotBlank(message = "Le nom du médecin prescripteur est obligatoire")
    @Column(nullable = false)
    private String medecin;

    @NotNull(message = "La date de l'ordonnance est obligatoire")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Column(name = "date_ordonnance", nullable = false)
    private LocalDate dateOrdonnance;
}

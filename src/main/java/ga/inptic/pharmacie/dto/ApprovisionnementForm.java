package ga.inptic.pharmacie.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Getter @Setter
public class ApprovisionnementForm {

    @NotNull(message = "Choisissez un fournisseur")
    private Long fournisseurId;

    @NotNull(message = "Choisissez un médicament")
    private Long medicamentId;

    @NotBlank(message = "Le numéro de lot est obligatoire")
    private String numeroLot;

    @NotNull(message = "La quantité est obligatoire")
    @Min(value = 1, message = "La quantité doit être au moins 1")
    private Integer quantite;

    @NotNull(message = "La date de péremption est obligatoire")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate datePeremption;
}

package ga.inptic.pharmacie.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter @Setter
public class VenteForm {
    private String numeroOrdonnance;
    private List<LigneForm> lignes = new ArrayList<>();
}

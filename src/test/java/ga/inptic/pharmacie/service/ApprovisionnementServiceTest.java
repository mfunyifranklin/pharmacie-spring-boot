package ga.inptic.pharmacie.service;

import ga.inptic.pharmacie.dto.ApprovisionnementForm;
import ga.inptic.pharmacie.entity.Approvisionnement;
import ga.inptic.pharmacie.entity.Fournisseur;
import ga.inptic.pharmacie.entity.Lot;
import ga.inptic.pharmacie.entity.Medicament;
import ga.inptic.pharmacie.exception.BusinessException;
import ga.inptic.pharmacie.repository.ApprovisionnementRepository;
import ga.inptic.pharmacie.repository.FournisseurRepository;
import ga.inptic.pharmacie.repository.LotRepository;
import ga.inptic.pharmacie.repository.MedicamentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ApprovisionnementServiceTest {

    @Mock private ApprovisionnementRepository approvisionnementRepository;
    @Mock private FournisseurRepository fournisseurRepository;
    @Mock private MedicamentRepository medicamentRepository;
    @Mock private LotRepository lotRepository;
    @Mock private JournalService journalService;

    @InjectMocks private ApprovisionnementService service;

    private Medicament medicament;

    @BeforeEach
    void init() {
        Fournisseur fournisseur = new Fournisseur();
        fournisseur.setId(1L);
        fournisseur.setNom("Gabon Pharma");
        medicament = new Medicament();
        medicament.setId(1L);
        medicament.setNom("Doliprane 500");
        when(fournisseurRepository.findById(1L)).thenReturn(Optional.of(fournisseur));
        when(medicamentRepository.findById(1L)).thenReturn(Optional.of(medicament));
        when(approvisionnementRepository.save(any(Approvisionnement.class))).thenAnswer(i -> i.getArgument(0));
    }

    private ApprovisionnementForm form(int quantite, LocalDate peremption) {
        ApprovisionnementForm f = new ApprovisionnementForm();
        f.setFournisseurId(1L);
        f.setMedicamentId(1L);
        f.setNumeroLot("LOT-X");
        f.setQuantite(quantite);
        f.setDatePeremption(peremption);
        return f;
    }

    @Test
    void reception_cree_un_nouveau_lot() {
        when(lotRepository.findByMedicamentIdAndNumero(1L, "LOT-X")).thenReturn(Optional.empty());

        Approvisionnement a = service.enregistrer(form(50, LocalDate.now().plusMonths(12)));

        assertEquals(50, a.getQuantite());
        verify(lotRepository).save(any(Lot.class));
    }

    @Test
    void reception_sur_un_lot_existant_cumule_la_quantite() {
        Lot existant = new Lot();
        existant.setNumero("LOT-X");
        existant.setMedicament(medicament);
        existant.setQuantite(10);
        existant.setDatePeremption(LocalDate.now().plusMonths(6));
        when(lotRepository.findByMedicamentIdAndNumero(1L, "LOT-X")).thenReturn(Optional.of(existant));

        service.enregistrer(form(40, LocalDate.now().plusMonths(6)));

        assertEquals(50, existant.getQuantite());
    }

    @Test
    void reception_refusee_si_le_lot_est_deja_perime() {
        assertThrows(BusinessException.class, () -> service.enregistrer(form(10, LocalDate.now().minusDays(1))));
        verify(lotRepository, never()).save(any(Lot.class));
    }
}

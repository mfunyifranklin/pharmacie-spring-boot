package ga.inptic.pharmacie.service;

import ga.inptic.pharmacie.dto.LigneForm;
import ga.inptic.pharmacie.dto.VenteForm;
import ga.inptic.pharmacie.entity.Lot;
import ga.inptic.pharmacie.entity.Medicament;
import ga.inptic.pharmacie.entity.Role;
import ga.inptic.pharmacie.entity.Utilisateur;
import ga.inptic.pharmacie.entity.Vente;
import ga.inptic.pharmacie.exception.BusinessException;
import ga.inptic.pharmacie.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class VenteServiceTest {

    @Mock private MedicamentRepository medicamentRepository;
    @Mock private LotRepository lotRepository;
    @Mock private VenteRepository venteRepository;
    @Mock private OrdonnanceRepository ordonnanceRepository;
    @Mock private UtilisateurRepository utilisateurRepository;
    @Mock private JournalService journalService;

    @InjectMocks private VenteService venteService;

    private Medicament paracetamol;
    private Medicament amoxicilline;

    @BeforeEach
    void init() {
        Utilisateur vendeur = new Utilisateur();
        vendeur.setId(1L);
        vendeur.setUsername("vendeur");
        vendeur.setRole(Role.VENDEUR);
        when(utilisateurRepository.findByUsername("vendeur")).thenReturn(Optional.of(vendeur));

        paracetamol = medicament(1L, "Doliprane 500", "500", false);
        amoxicilline = medicament(2L, "Clamoxyl 1g", "1200", true);
        when(medicamentRepository.findById(1L)).thenReturn(Optional.of(paracetamol));
        when(medicamentRepository.findById(2L)).thenReturn(Optional.of(amoxicilline));
        when(venteRepository.save(any(Vente.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    private Medicament medicament(Long id, String nom, String prix, boolean ordonnance) {
        Medicament m = new Medicament();
        m.setId(id);
        m.setNom(nom);
        m.setPrix(new BigDecimal(prix));
        m.setSurOrdonnance(ordonnance);
        return m;
    }

    private Lot lot(Long id, String numero, Medicament m, int quantite, int joursAvantPeremption) {
        Lot l = new Lot();
        l.setId(id);
        l.setNumero(numero);
        l.setMedicament(m);
        l.setQuantite(quantite);
        l.setDatePeremption(LocalDate.now().plusDays(joursAvantPeremption));
        return l;
    }

    private VenteForm form(Long medicamentId, int quantite, String ordonnance) {
        LigneForm ligne = new LigneForm();
        ligne.setMedicamentId(medicamentId);
        ligne.setQuantite(quantite);
        VenteForm f = new VenteForm();
        f.getLignes().add(ligne);
        f.setNumeroOrdonnance(ordonnance);
        return f;
    }

    @Test
    void vente_valide_decremente_le_stock_et_calcule_le_total() {
        Lot lot = lot(10L, "L1", paracetamol, 20, 200);
        when(lotRepository.findDisponiblesFefo(eq(1L), any(LocalDate.class))).thenReturn(List.of(lot));

        Vente vente = venteService.enregistrer(form(1L, 5, null), "vendeur");

        assertEquals(15, lot.getQuantite());
        assertEquals(0, new BigDecimal("2500").compareTo(vente.getTotal()));
        assertEquals(1, vente.getLignes().size());
    }

    @Test
    void vente_refusee_si_stock_insuffisant() {
        Lot lot = lot(10L, "L1", paracetamol, 2, 200);
        when(lotRepository.findDisponiblesFefo(eq(1L), any(LocalDate.class))).thenReturn(List.of(lot));

        BusinessException e = assertThrows(BusinessException.class,
                () -> venteService.enregistrer(form(1L, 5, null), "vendeur"));

        assertTrue(e.getMessage().contains("Stock insuffisant"));
        assertEquals(2, lot.getQuantite());
        verify(venteRepository, never()).save(any(Vente.class));
    }

    @Test
    void vente_refusee_si_seuls_des_lots_perimes_existent() {
        // la requête FEFO exclut les lots périmés : aucun lot vendable n'est renvoyé (R1)
        when(lotRepository.findDisponiblesFefo(eq(1L), any(LocalDate.class))).thenReturn(List.of());

        assertThrows(BusinessException.class, () -> venteService.enregistrer(form(1L, 1, null), "vendeur"));
        verify(venteRepository, never()).save(any(Vente.class));
    }

    @Test
    void fefo_consomme_d_abord_le_lot_qui_expire_le_plus_tot() {
        Lot proche = lot(10L, "PROCHE", paracetamol, 3, 10);
        Lot lointain = lot(11L, "LOINTAIN", paracetamol, 10, 300);
        when(lotRepository.findDisponiblesFefo(eq(1L), any(LocalDate.class))).thenReturn(List.of(proche, lointain));

        Vente vente = venteService.enregistrer(form(1L, 5, null), "vendeur");

        assertEquals(0, proche.getQuantite());
        assertEquals(8, lointain.getQuantite());
        assertEquals(2, vente.getLignes().size());
        assertEquals(0, new BigDecimal("2500").compareTo(vente.getTotal()));
    }

    @Test
    void ordonnance_obligatoire_pour_un_medicament_sous_ordonnance() {
        Lot lot = lot(20L, "A1", amoxicilline, 10, 200);
        when(lotRepository.findDisponiblesFefo(eq(2L), any(LocalDate.class))).thenReturn(List.of(lot));

        BusinessException e = assertThrows(BusinessException.class,
                () -> venteService.enregistrer(form(2L, 1, null), "vendeur"));

        assertTrue(e.getMessage().contains("ordonnance"));
        assertEquals(10, lot.getQuantite());
    }

    @Test
    void ordonnance_inconnue_refusee_puis_ordonnance_connue_acceptee() {
        Lot lot = lot(20L, "A1", amoxicilline, 10, 200);
        when(lotRepository.findDisponiblesFefo(eq(2L), any(LocalDate.class))).thenReturn(List.of(lot));
        when(ordonnanceRepository.existsByNumero("ORD-1")).thenReturn(false);
        when(ordonnanceRepository.existsByNumero("ORD-2")).thenReturn(true);

        assertThrows(BusinessException.class, () -> venteService.enregistrer(form(2L, 1, "ORD-1"), "vendeur"));

        Vente vente = venteService.enregistrer(form(2L, 2, "ORD-2"), "vendeur");
        assertEquals("ORD-2", vente.getNumeroOrdonnance());
        assertEquals(8, lot.getQuantite());
    }

    @Test
    void vente_sans_aucune_ligne_refusee() {
        assertThrows(BusinessException.class, () -> venteService.enregistrer(new VenteForm(), "vendeur"));
    }
}

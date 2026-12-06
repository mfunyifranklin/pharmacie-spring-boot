package ga.inptic.pharmacie.service;

import ga.inptic.pharmacie.dto.LigneForm;
import ga.inptic.pharmacie.dto.VenteForm;
import ga.inptic.pharmacie.entity.*;
import ga.inptic.pharmacie.exception.BusinessException;
import ga.inptic.pharmacie.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class VenteService {

    private final MedicamentRepository medicamentRepository;
    private final LotRepository lotRepository;
    private final VenteRepository venteRepository;
    private final OrdonnanceRepository ordonnanceRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final JournalService journalService;

    public Page<Vente> lister(int page) {
        return venteRepository.findAllByOrderByDateVenteDesc(PageRequest.of(page, 10));
    }

    public Vente trouver(Long id) {
        return venteRepository.findById(id).orElseThrow(() -> new NoSuchElementException("Vente introuvable : " + id));
    }

    /**
     * Enregistre une vente au comptoir.
     * R1 : un lot périmé n'est jamais vendu. R2 : sortie FEFO. R3 : ordonnance obligatoire pour les médicaments concernés.
     * Toute l'opération est transactionnelle (S6) : en cas d'erreur, aucun stock n'est modifié.
     */
    @Transactional
    public Vente enregistrer(VenteForm form, String username) {
        Utilisateur vendeur = utilisateurRepository.findByUsername(username)
                .orElseThrow(() -> new BusinessException("Vendeur introuvable."));

        // 1) Regroupement des lignes saisies (un même médicament saisi deux fois est cumulé)
        Map<Medicament, Integer> demandes = new LinkedHashMap<>();
        boolean ordonnanceRequise = false;
        for (LigneForm ligne : form.getLignes()) {
            if (ligne.getMedicamentId() == null) {
                continue; // ligne vide
            }
            if (ligne.getQuantite() == null || ligne.getQuantite() <= 0) {
                throw new BusinessException("La quantité de chaque ligne doit être supérieure à 0.");
            }
            Medicament m = medicamentRepository.findById(ligne.getMedicamentId())
                    .orElseThrow(() -> new BusinessException("Médicament introuvable."));
            ordonnanceRequise |= m.isSurOrdonnance();
            demandes.merge(m, ligne.getQuantite(), Integer::sum);
        }
        if (demandes.isEmpty()) {
            throw new BusinessException("La vente doit contenir au moins un médicament.");
        }

        // 2) R3 : ordonnance
        String numeroOrdonnance = form.getNumeroOrdonnance() == null ? null : form.getNumeroOrdonnance().trim();
        if (ordonnanceRequise) {
            if (numeroOrdonnance == null || numeroOrdonnance.isEmpty()) {
                throw new BusinessException("Un numéro d'ordonnance est obligatoire pour ce médicament.");
            }
            if (!ordonnanceRepository.existsByNumero(numeroOrdonnance)) {
                throw new BusinessException("Aucune ordonnance enregistrée sous le numéro « " + numeroOrdonnance + " ».");
            }
        }

        // 3) R1 + R2 : sortie de stock FEFO sur les lots non périmés
        Vente vente = new Vente();
        vente.setDateVente(LocalDateTime.now());
        vente.setVendeur(vendeur);
        vente.setNumeroOrdonnance(numeroOrdonnance == null || numeroOrdonnance.isEmpty() ? null : numeroOrdonnance);

        LocalDate aujourdhui = LocalDate.now();
        BigDecimal total = BigDecimal.ZERO;

        for (Map.Entry<Medicament, Integer> demande : demandes.entrySet()) {
            Medicament medicament = demande.getKey();
            int restant = demande.getValue();

            List<Lot> lots = lotRepository.findDisponiblesFefo(medicament.getId(), aujourdhui);
            long disponible = lots.stream().mapToLong(Lot::getQuantite).sum();
            if (disponible < restant) {
                throw new BusinessException("Stock insuffisant pour « " + medicament.getNom() + " » : "
                        + disponible + " disponible(s) (les lots périmés ne sont pas vendables), " + restant + " demandé(s).");
            }

            for (Lot lot : lots) {
                if (restant == 0) {
                    break;
                }
                int prelevement = Math.min(lot.getQuantite(), restant);
                lot.setQuantite(lot.getQuantite() - prelevement);
                lotRepository.save(lot);
                restant -= prelevement;

                LigneVente lv = new LigneVente();
                lv.setVente(vente);
                lv.setMedicament(medicament);
                lv.setLot(lot);
                lv.setQuantite(prelevement);
                lv.setPrixUnitaire(medicament.getPrix());
                vente.getLignes().add(lv);
                total = total.add(lv.getSousTotal());
            }
        }

        vente.setTotal(total);
        Vente saved = venteRepository.save(vente);
        journalService.tracer("VENTE", "Vente n°" + saved.getId() + " - total " + total + " FCFA");
        return saved;
    }
}

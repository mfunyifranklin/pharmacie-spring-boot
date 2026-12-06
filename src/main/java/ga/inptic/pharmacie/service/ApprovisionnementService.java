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
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class ApprovisionnementService {

    private final ApprovisionnementRepository approvisionnementRepository;
    private final FournisseurRepository fournisseurRepository;
    private final MedicamentRepository medicamentRepository;
    private final LotRepository lotRepository;
    private final JournalService journalService;

    public Page<Approvisionnement> lister(int page) {
        return approvisionnementRepository.findAllByOrderByDateApprovisionnementDescIdDesc(PageRequest.of(page, 10));
    }

    /** Enregistre une réception et alimente (ou crée) le lot correspondant. */
    @Transactional
    public Approvisionnement enregistrer(ApprovisionnementForm form) {
        if (!form.getDatePeremption().isAfter(LocalDate.now())) {
            throw new BusinessException("Impossible de réceptionner un lot déjà périmé ou périmant aujourd'hui.");
        }
        Fournisseur fournisseur = fournisseurRepository.findById(form.getFournisseurId())
                .orElseThrow(() -> new BusinessException("Fournisseur introuvable."));
        Medicament medicament = medicamentRepository.findById(form.getMedicamentId())
                .orElseThrow(() -> new BusinessException("Médicament introuvable."));

        Lot lot = lotRepository.findByMedicamentIdAndNumero(medicament.getId(), form.getNumeroLot().trim())
                .orElseGet(() -> {
                    Lot nouveau = new Lot();
                    nouveau.setMedicament(medicament);
                    nouveau.setNumero(form.getNumeroLot().trim());
                    nouveau.setDatePeremption(form.getDatePeremption());
                    nouveau.setQuantite(0);
                    return nouveau;
                });
        lot.setQuantite(lot.getQuantite() + form.getQuantite());
        lotRepository.save(lot);

        Approvisionnement a = new Approvisionnement();
        a.setFournisseur(fournisseur);
        a.setMedicament(medicament);
        a.setNumeroLot(lot.getNumero());
        a.setQuantite(form.getQuantite());
        a.setDatePeremption(lot.getDatePeremption());
        a.setDateApprovisionnement(LocalDate.now());
        Approvisionnement saved = approvisionnementRepository.save(a);

        journalService.tracer("APPROVISIONNEMENT", form.getQuantite() + " x " + medicament.getNom()
                + " (lot " + lot.getNumero() + ") de " + fournisseur.getNom());
        return saved;
    }
}

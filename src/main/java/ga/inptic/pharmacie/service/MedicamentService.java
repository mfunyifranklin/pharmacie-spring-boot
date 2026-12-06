package ga.inptic.pharmacie.service;

import ga.inptic.pharmacie.entity.Lot;
import ga.inptic.pharmacie.entity.Medicament;
import ga.inptic.pharmacie.exception.BusinessException;
import ga.inptic.pharmacie.repository.LotRepository;
import ga.inptic.pharmacie.repository.MedicamentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class MedicamentService {

    private final MedicamentRepository medicamentRepository;
    private final LotRepository lotRepository;
    private final JournalService journalService;

    public Page<Medicament> rechercher(String q, Pageable pageable) {
        if (q == null || q.isBlank()) {
            return medicamentRepository.findAll(pageable);
        }
        return medicamentRepository.findByNomContainingIgnoreCaseOrDciContainingIgnoreCase(q.trim(), q.trim(), pageable);
    }

    public List<Medicament> tous() {
        return medicamentRepository.findAll();
    }

    public Medicament trouver(Long id) {
        return medicamentRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Médicament introuvable : " + id));
    }

    public long stockDisponible(Long medicamentId) {
        return lotRepository.stockDisponible(medicamentId, LocalDate.now());
    }

    public List<Lot> lots(Long medicamentId) {
        return lotRepository.findByMedicamentIdOrderByDatePeremptionAsc(medicamentId);
    }

    @Transactional
    public Medicament enregistrer(Medicament medicament) {
        boolean creation = medicament.getId() == null;
        Medicament saved = medicamentRepository.save(medicament);
        journalService.tracer(creation ? "MEDICAMENT_CREE" : "MEDICAMENT_MODIFIE", saved.getNom());
        return saved;
    }

    @Transactional
    public void supprimer(Long id) {
        Medicament m = trouver(id);
        if (lotRepository.existsByMedicamentId(id)) {
            throw new BusinessException("Impossible de supprimer « " + m.getNom() + " » : des lots sont enregistrés pour ce médicament.");
        }
        medicamentRepository.delete(m);
        medicamentRepository.flush();
        journalService.tracer("MEDICAMENT_SUPPRIME", m.getNom());
    }
}

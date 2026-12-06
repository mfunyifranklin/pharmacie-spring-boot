package ga.inptic.pharmacie.service;

import ga.inptic.pharmacie.entity.Ordonnance;
import ga.inptic.pharmacie.exception.BusinessException;
import ga.inptic.pharmacie.repository.OrdonnanceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class OrdonnanceService {

    private final OrdonnanceRepository repository;
    private final JournalService journalService;

    public Page<Ordonnance> rechercher(String q, Pageable pageable) {
        if (q == null || q.isBlank()) {
            return repository.findAll(pageable);
        }
        return repository.findByNumeroContainingIgnoreCaseOrPatientContainingIgnoreCase(q.trim(), q.trim(), pageable);
    }

    public Ordonnance trouver(Long id) {
        return repository.findById(id).orElseThrow(() -> new NoSuchElementException("Ordonnance introuvable : " + id));
    }

    @Transactional
    public Ordonnance enregistrer(Ordonnance o) {
        repository.findByNumero(o.getNumero()).ifPresent(existante -> {
            if (!existante.getId().equals(o.getId())) {
                throw new BusinessException("Une ordonnance portant le numéro " + o.getNumero() + " existe déjà.");
            }
        });
        boolean creation = o.getId() == null;
        Ordonnance saved = repository.save(o);
        journalService.tracer(creation ? "ORDONNANCE_CREEE" : "ORDONNANCE_MODIFIEE", saved.getNumero());
        return saved;
    }

    @Transactional
    public void supprimer(Long id) {
        Ordonnance o = trouver(id);
        repository.delete(o);
        journalService.tracer("ORDONNANCE_SUPPRIMEE", o.getNumero());
    }
}

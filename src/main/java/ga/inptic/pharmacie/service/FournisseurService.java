package ga.inptic.pharmacie.service;

import ga.inptic.pharmacie.entity.Fournisseur;
import ga.inptic.pharmacie.repository.FournisseurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class FournisseurService {

    private final FournisseurRepository repository;
    private final JournalService journalService;

    public Page<Fournisseur> rechercher(String q, Pageable pageable) {
        if (q == null || q.isBlank()) {
            return repository.findAll(pageable);
        }
        return repository.findByNomContainingIgnoreCase(q.trim(), pageable);
    }

    public List<Fournisseur> tous() {
        return repository.findAll();
    }

    public Fournisseur trouver(Long id) {
        return repository.findById(id).orElseThrow(() -> new NoSuchElementException("Fournisseur introuvable : " + id));
    }

    @Transactional
    public Fournisseur enregistrer(Fournisseur f) {
        boolean creation = f.getId() == null;
        Fournisseur saved = repository.save(f);
        journalService.tracer(creation ? "FOURNISSEUR_CREE" : "FOURNISSEUR_MODIFIE", saved.getNom());
        return saved;
    }

    @Transactional
    public void supprimer(Long id) {
        Fournisseur f = trouver(id);
        repository.delete(f);
        repository.flush();
        journalService.tracer("FOURNISSEUR_SUPPRIME", f.getNom());
    }
}

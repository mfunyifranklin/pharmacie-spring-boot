package ga.inptic.pharmacie.repository;

import ga.inptic.pharmacie.entity.Fournisseur;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FournisseurRepository extends JpaRepository<Fournisseur, Long> {
    Page<Fournisseur> findByNomContainingIgnoreCase(String nom, Pageable pageable);
}

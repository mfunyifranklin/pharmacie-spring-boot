package ga.inptic.pharmacie.repository;

import ga.inptic.pharmacie.entity.Ordonnance;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OrdonnanceRepository extends JpaRepository<Ordonnance, Long> {

    boolean existsByNumero(String numero);

    Optional<Ordonnance> findByNumero(String numero);

    Page<Ordonnance> findByNumeroContainingIgnoreCaseOrPatientContainingIgnoreCase(String numero, String patient, Pageable pageable);
}

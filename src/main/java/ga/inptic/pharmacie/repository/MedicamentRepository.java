package ga.inptic.pharmacie.repository;

import ga.inptic.pharmacie.entity.Medicament;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface MedicamentRepository extends JpaRepository<Medicament, Long> {

    Page<Medicament> findByNomContainingIgnoreCaseOrDciContainingIgnoreCase(String nom, String dci, Pageable pageable);

    /** Médicaments dont le stock vendable (lots non périmés) est inférieur ou égal au stock minimum. */
    @Query("select m from Medicament m where m.stockMinimum >= "
            + "(select coalesce(sum(l.quantite), 0) from Lot l where l.medicament = m and l.datePeremption >= :today) "
            + "order by m.nom")
    List<Medicament> findEnAlerteStock(@Param("today") LocalDate today);
}

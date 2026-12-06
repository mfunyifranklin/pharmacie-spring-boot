package ga.inptic.pharmacie.repository;

import ga.inptic.pharmacie.entity.Lot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface LotRepository extends JpaRepository<Lot, Long> {

    /** Lots vendables d'un médicament, du plus proche de la péremption au plus lointain (FEFO). */
    @Query("select l from Lot l where l.medicament.id = :medicamentId and l.quantite > 0 "
            + "and l.datePeremption >= :today order by l.datePeremption asc, l.id asc")
    List<Lot> findDisponiblesFefo(@Param("medicamentId") Long medicamentId, @Param("today") LocalDate today);

    @Query("select coalesce(sum(l.quantite), 0) from Lot l where l.medicament.id = :medicamentId and l.datePeremption >= :today")
    long stockDisponible(@Param("medicamentId") Long medicamentId, @Param("today") LocalDate today);

    List<Lot> findByMedicamentIdOrderByDatePeremptionAsc(Long medicamentId);

    Optional<Lot> findByMedicamentIdAndNumero(Long medicamentId, String numero);

    List<Lot> findByQuantiteGreaterThanAndDatePeremptionBetweenOrderByDatePeremptionAsc(int quantite, LocalDate debut, LocalDate fin);

    List<Lot> findByQuantiteGreaterThanAndDatePeremptionBeforeOrderByDatePeremptionAsc(int quantite, LocalDate date);

    long countByQuantiteGreaterThanAndDatePeremptionBetween(int quantite, LocalDate debut, LocalDate fin);

    boolean existsByMedicamentId(Long medicamentId);
}

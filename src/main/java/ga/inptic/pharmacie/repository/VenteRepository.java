package ga.inptic.pharmacie.repository;

import ga.inptic.pharmacie.entity.Vente;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface VenteRepository extends JpaRepository<Vente, Long> {

    Page<Vente> findAllByOrderByDateVenteDesc(Pageable pageable);

    List<Vente> findByDateVenteBetweenOrderByDateVenteAsc(LocalDateTime debut, LocalDateTime fin);

    @Query("select coalesce(sum(v.total), 0) from Vente v where v.dateVente >= :debut and v.dateVente < :fin")
    BigDecimal chiffreAffaires(@Param("debut") LocalDateTime debut, @Param("fin") LocalDateTime fin);

    long countByDateVenteBetween(LocalDateTime debut, LocalDateTime fin);
}

package ga.inptic.pharmacie.repository;

import ga.inptic.pharmacie.entity.Approvisionnement;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApprovisionnementRepository extends JpaRepository<Approvisionnement, Long> {
    Page<Approvisionnement> findAllByOrderByDateApprovisionnementDescIdDesc(Pageable pageable);
}

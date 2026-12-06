package ga.inptic.pharmacie.service;

import ga.inptic.pharmacie.entity.Lot;
import ga.inptic.pharmacie.entity.Medicament;
import ga.inptic.pharmacie.repository.LotRepository;
import ga.inptic.pharmacie.repository.MedicamentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

/** Alertes : stock minimum et péremption proche (F4). */
@Service
@RequiredArgsConstructor
public class AlerteService {

    private final MedicamentRepository medicamentRepository;
    private final LotRepository lotRepository;

    @Value("${pharmacie.alerte.jours-peremption:30}")
    private int joursPeremption;

    public int getJoursPeremption() {
        return joursPeremption;
    }

    public List<Medicament> medicamentsEnAlerteStock() {
        return medicamentRepository.findEnAlerteStock(LocalDate.now());
    }

    public List<Lot> lotsProchesPeremption() {
        LocalDate today = LocalDate.now();
        return lotRepository.findByQuantiteGreaterThanAndDatePeremptionBetweenOrderByDatePeremptionAsc(
                0, today, today.plusDays(joursPeremption));
    }

    public List<Lot> lotsPerimes() {
        return lotRepository.findByQuantiteGreaterThanAndDatePeremptionBeforeOrderByDatePeremptionAsc(0, LocalDate.now());
    }
}

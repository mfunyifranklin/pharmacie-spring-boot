package ga.inptic.pharmacie.service;

import ga.inptic.pharmacie.entity.Vente;
import ga.inptic.pharmacie.repository.VenteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Rapport des ventes journalier (F7). */
@Service
@RequiredArgsConstructor
public class RapportService {

    private final VenteRepository venteRepository;

    public List<Vente> ventesDuJour(LocalDate jour) {
        return venteRepository.findByDateVenteBetweenOrderByDateVenteAsc(jour.atStartOfDay(), jour.plusDays(1).atStartOfDay());
    }

    public BigDecimal chiffreAffairesDuJour(LocalDate jour) {
        return venteRepository.chiffreAffaires(jour.atStartOfDay(), jour.plusDays(1).atStartOfDay());
    }
}

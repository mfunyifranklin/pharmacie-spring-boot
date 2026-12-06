package ga.inptic.pharmacie.controller;

import ga.inptic.pharmacie.service.AlerteService;
import ga.inptic.pharmacie.service.MedicamentService;
import ga.inptic.pharmacie.service.RapportService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDate;

/** Tableau de bord de synthèse (S7). */
@Controller
@RequiredArgsConstructor
public class DashboardController {

    private final MedicamentService medicamentService;
    private final AlerteService alerteService;
    private final RapportService rapportService;

    @GetMapping("/")
    public String accueil(Model model) {
        LocalDate aujourdhui = LocalDate.now();
        model.addAttribute("nbMedicaments", medicamentService.tous().size());
        model.addAttribute("nbVentesJour", rapportService.ventesDuJour(aujourdhui).size());
        model.addAttribute("caJour", rapportService.chiffreAffairesDuJour(aujourdhui));
        model.addAttribute("nbAlertesStock", alerteService.medicamentsEnAlerteStock().size());
        model.addAttribute("nbLotsProches", alerteService.lotsProchesPeremption().size());
        model.addAttribute("nbLotsPerimes", alerteService.lotsPerimes().size());
        return "dashboard";
    }
}

package ga.inptic.pharmacie.controller;

import ga.inptic.pharmacie.entity.Medicament;
import ga.inptic.pharmacie.service.AlerteService;
import ga.inptic.pharmacie.service.MedicamentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequiredArgsConstructor
public class AlerteController {

    private final AlerteService alerteService;
    private final MedicamentService medicamentService;

    @GetMapping("/alertes")
    public String alertes(Model model) {
        List<Medicament> stockBas = alerteService.medicamentsEnAlerteStock();
        Map<Long, Long> stocks = new HashMap<>();
        stockBas.forEach(m -> stocks.put(m.getId(), medicamentService.stockDisponible(m.getId())));
        model.addAttribute("stockBas", stockBas);
        model.addAttribute("stocks", stocks);
        model.addAttribute("lotsProches", alerteService.lotsProchesPeremption());
        model.addAttribute("lotsPerimes", alerteService.lotsPerimes());
        model.addAttribute("jours", alerteService.getJoursPeremption());
        return "alertes";
    }
}

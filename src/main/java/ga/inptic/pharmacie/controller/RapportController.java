package ga.inptic.pharmacie.controller;

import ga.inptic.pharmacie.service.RapportService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;

@Controller
@RequiredArgsConstructor
public class RapportController {

    private final RapportService rapportService;

    @GetMapping("/rapports/journalier")
    public String journalier(@RequestParam(required = false)
                             @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date, Model model) {
        LocalDate jour = date != null ? date : LocalDate.now();
        model.addAttribute("jour", jour);
        model.addAttribute("ventes", rapportService.ventesDuJour(jour));
        model.addAttribute("total", rapportService.chiffreAffairesDuJour(jour));
        return "rapports/journalier";
    }
}

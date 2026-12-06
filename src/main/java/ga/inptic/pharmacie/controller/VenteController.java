package ga.inptic.pharmacie.controller;

import ga.inptic.pharmacie.dto.VenteForm;
import ga.inptic.pharmacie.entity.Vente;
import ga.inptic.pharmacie.exception.BusinessException;
import ga.inptic.pharmacie.service.MedicamentService;
import ga.inptic.pharmacie.service.VenteService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequestMapping("/ventes")
@RequiredArgsConstructor
public class VenteController {

    private final VenteService venteService;
    private final MedicamentService medicamentService;

    @GetMapping
    public String liste(@RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("page", venteService.lister(Math.max(page, 0)));
        model.addAttribute("base", "/ventes");
        return "ventes/liste";
    }

    @GetMapping("/nouvelle")
    public String nouvelle(Model model) {
        model.addAttribute("form", new VenteForm());
        model.addAttribute("medicaments", medicamentService.tous());
        return "ventes/form";
    }

    @PostMapping
    public String enregistrer(@ModelAttribute("form") VenteForm form, Principal principal,
                              Model model, RedirectAttributes ra) {
        try {
            Vente vente = venteService.enregistrer(form, principal.getName());
            ra.addFlashAttribute("succes", "Vente enregistrée.");
            return "redirect:/ventes/" + vente.getId() + "/ticket";
        } catch (BusinessException e) {
            model.addAttribute("erreur", e.getMessage());
            model.addAttribute("medicaments", medicamentService.tous());
            return "ventes/form";
        }
    }

    @GetMapping("/{id}/ticket")
    public String ticket(@PathVariable Long id, Model model) {
        model.addAttribute("vente", venteService.trouver(id));
        return "ventes/ticket";
    }
}

package ga.inptic.pharmacie.controller;

import ga.inptic.pharmacie.entity.Ordonnance;
import ga.inptic.pharmacie.exception.BusinessException;
import ga.inptic.pharmacie.service.OrdonnanceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/ordonnances")
@RequiredArgsConstructor
public class OrdonnanceController {

    private final OrdonnanceService service;

    @GetMapping
    public String liste(@RequestParam(defaultValue = "") String q,
                        @RequestParam(defaultValue = "0") int page,
                        @RequestParam(defaultValue = "desc") String dir,
                        Model model) {
        Sort.Direction direction = "asc".equalsIgnoreCase(dir) ? Sort.Direction.ASC : Sort.Direction.DESC;
        model.addAttribute("page", service.rechercher(q, PageRequest.of(Math.max(page, 0), 10, Sort.by(direction, "dateOrdonnance"))));
        model.addAttribute("q", q);
        model.addAttribute("dir", direction == Sort.Direction.ASC ? "asc" : "desc");
        model.addAttribute("base", "/ordonnances");
        return "ordonnances/liste";
    }

    @GetMapping("/nouveau")
    public String nouveau(Model model) {
        model.addAttribute("ordonnance", new Ordonnance());
        return "ordonnances/form";
    }

    @GetMapping("/{id}/modifier")
    public String modifier(@PathVariable Long id, Model model) {
        model.addAttribute("ordonnance", service.trouver(id));
        return "ordonnances/form";
    }

    @PostMapping
    public String enregistrer(@Valid @ModelAttribute("ordonnance") Ordonnance ordonnance,
                              BindingResult resultat, RedirectAttributes ra) {
        if (resultat.hasErrors()) {
            return "ordonnances/form";
        }
        try {
            service.enregistrer(ordonnance);
        } catch (BusinessException e) {
            resultat.rejectValue("numero", "doublon", e.getMessage());
            return "ordonnances/form";
        }
        ra.addFlashAttribute("succes", "Ordonnance enregistrée avec succès.");
        return "redirect:/ordonnances";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes ra) {
        service.supprimer(id);
        ra.addFlashAttribute("succes", "Ordonnance supprimée.");
        return "redirect:/ordonnances";
    }
}

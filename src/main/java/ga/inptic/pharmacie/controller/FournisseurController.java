package ga.inptic.pharmacie.controller;

import ga.inptic.pharmacie.entity.Fournisseur;
import ga.inptic.pharmacie.service.FournisseurService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/fournisseurs")
@RequiredArgsConstructor
public class FournisseurController {

    private final FournisseurService service;

    @GetMapping
    public String liste(@RequestParam(defaultValue = "") String q,
                        @RequestParam(defaultValue = "0") int page,
                        @RequestParam(defaultValue = "asc") String dir,
                        Model model) {
        Sort.Direction direction = "desc".equalsIgnoreCase(dir) ? Sort.Direction.DESC : Sort.Direction.ASC;
        model.addAttribute("page", service.rechercher(q, PageRequest.of(Math.max(page, 0), 10, Sort.by(direction, "nom"))));
        model.addAttribute("q", q);
        model.addAttribute("dir", direction == Sort.Direction.ASC ? "asc" : "desc");
        model.addAttribute("base", "/fournisseurs");
        return "fournisseurs/liste";
    }

    @GetMapping("/nouveau")
    public String nouveau(Model model) {
        model.addAttribute("fournisseur", new Fournisseur());
        return "fournisseurs/form";
    }

    @GetMapping("/{id}/modifier")
    public String modifier(@PathVariable Long id, Model model) {
        model.addAttribute("fournisseur", service.trouver(id));
        return "fournisseurs/form";
    }

    @PostMapping
    public String enregistrer(@Valid @ModelAttribute("fournisseur") Fournisseur fournisseur,
                              BindingResult resultat, RedirectAttributes ra) {
        if (resultat.hasErrors()) {
            return "fournisseurs/form";
        }
        service.enregistrer(fournisseur);
        ra.addFlashAttribute("succes", "Fournisseur enregistré avec succès.");
        return "redirect:/fournisseurs";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes ra) {
        try {
            service.supprimer(id);
            ra.addFlashAttribute("succes", "Fournisseur supprimé.");
        } catch (DataIntegrityViolationException e) {
            ra.addFlashAttribute("erreur", "Suppression impossible : ce fournisseur a des approvisionnements enregistrés.");
        }
        return "redirect:/fournisseurs";
    }
}

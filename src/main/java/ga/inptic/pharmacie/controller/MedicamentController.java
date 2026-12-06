package ga.inptic.pharmacie.controller;

import ga.inptic.pharmacie.entity.Medicament;
import ga.inptic.pharmacie.exception.BusinessException;
import ga.inptic.pharmacie.service.MedicamentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Controller
@RequestMapping("/medicaments")
@RequiredArgsConstructor
public class MedicamentController {

    private static final Set<String> CHAMPS_TRI = Set.of("nom", "dci", "forme", "prix");

    private final MedicamentService service;

    @GetMapping
    public String liste(@RequestParam(defaultValue = "") String q,
                        @RequestParam(defaultValue = "0") int page,
                        @RequestParam(defaultValue = "nom") String sort,
                        @RequestParam(defaultValue = "asc") String dir,
                        Model model) {
        String champ = CHAMPS_TRI.contains(sort) ? sort : "nom";
        Sort.Direction direction = "desc".equalsIgnoreCase(dir) ? Sort.Direction.DESC : Sort.Direction.ASC;
        Page<Medicament> resultat = service.rechercher(q, PageRequest.of(Math.max(page, 0), 10, Sort.by(direction, champ)));

        Map<Long, Long> stocks = new HashMap<>();
        resultat.forEach(m -> stocks.put(m.getId(), service.stockDisponible(m.getId())));

        model.addAttribute("page", resultat);
        model.addAttribute("stocks", stocks);
        model.addAttribute("q", q);
        model.addAttribute("sort", champ);
        model.addAttribute("dir", direction == Sort.Direction.ASC ? "asc" : "desc");
        model.addAttribute("base", "/medicaments");
        return "medicaments/liste";
    }

    @GetMapping("/nouveau")
    public String nouveau(Model model) {
        model.addAttribute("medicament", new Medicament());
        return "medicaments/form";
    }

    @GetMapping("/{id}/modifier")
    public String modifier(@PathVariable Long id, Model model) {
        model.addAttribute("medicament", service.trouver(id));
        return "medicaments/form";
    }

    @PostMapping
    public String enregistrer(@Valid @ModelAttribute("medicament") Medicament medicament,
                              BindingResult resultat, RedirectAttributes ra) {
        if (resultat.hasErrors()) {
            return "medicaments/form";
        }
        service.enregistrer(medicament);
        ra.addFlashAttribute("succes", "Médicament enregistré avec succès.");
        return "redirect:/medicaments";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes ra) {
        try {
            service.supprimer(id);
            ra.addFlashAttribute("succes", "Médicament supprimé.");
        } catch (BusinessException | DataIntegrityViolationException e) {
            String message = e instanceof BusinessException
                    ? e.getMessage()
                    : "Suppression impossible : ce médicament est utilisé dans des ventes ou approvisionnements.";
            ra.addFlashAttribute("erreur", message);
        }
        return "redirect:/medicaments";
    }

    @GetMapping("/{id}/lots")
    public String lots(@PathVariable Long id, Model model) {
        model.addAttribute("medicament", service.trouver(id));
        model.addAttribute("lots", service.lots(id));
        model.addAttribute("stock", service.stockDisponible(id));
        return "medicaments/lots";
    }
}

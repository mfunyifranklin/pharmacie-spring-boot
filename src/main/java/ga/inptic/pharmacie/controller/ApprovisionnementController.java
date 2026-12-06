package ga.inptic.pharmacie.controller;

import ga.inptic.pharmacie.dto.ApprovisionnementForm;
import ga.inptic.pharmacie.exception.BusinessException;
import ga.inptic.pharmacie.service.ApprovisionnementService;
import ga.inptic.pharmacie.service.FournisseurService;
import ga.inptic.pharmacie.service.MedicamentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/approvisionnements")
@RequiredArgsConstructor
public class ApprovisionnementController {

    private final ApprovisionnementService service;
    private final FournisseurService fournisseurService;
    private final MedicamentService medicamentService;

    @GetMapping
    public String liste(@RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("page", service.lister(Math.max(page, 0)));
        model.addAttribute("base", "/approvisionnements");
        return "approvisionnements/liste";
    }

    @GetMapping("/nouveau")
    public String nouveau(Model model) {
        model.addAttribute("form", new ApprovisionnementForm());
        chargerListes(model);
        return "approvisionnements/form";
    }

    @PostMapping
    public String enregistrer(@Valid @ModelAttribute("form") ApprovisionnementForm form,
                              BindingResult resultat, Model model, RedirectAttributes ra) {
        if (!resultat.hasErrors()) {
            try {
                service.enregistrer(form);
                ra.addFlashAttribute("succes", "Approvisionnement enregistré : le stock a été mis à jour.");
                return "redirect:/approvisionnements";
            } catch (BusinessException e) {
                model.addAttribute("erreur", e.getMessage());
            }
        }
        chargerListes(model);
        return "approvisionnements/form";
    }

    private void chargerListes(Model model) {
        model.addAttribute("fournisseurs", fournisseurService.tous());
        model.addAttribute("medicaments", medicamentService.tous());
    }
}

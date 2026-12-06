package ga.inptic.pharmacie.controller;

import ga.inptic.pharmacie.entity.Role;
import ga.inptic.pharmacie.entity.Utilisateur;
import ga.inptic.pharmacie.exception.BusinessException;
import ga.inptic.pharmacie.service.JournalService;
import ga.inptic.pharmacie.service.UtilisateurService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequiredArgsConstructor
public class UtilisateurController {

    private final UtilisateurService service;
    private final JournalService journalService;

    @GetMapping("/utilisateurs")
    public String liste(Model model) {
        model.addAttribute("utilisateurs", service.tous());
        return "utilisateurs/liste";
    }

    @GetMapping("/utilisateurs/nouveau")
    public String nouveau(Model model) {
        model.addAttribute("utilisateur", new Utilisateur());
        model.addAttribute("roles", Role.values());
        return "utilisateurs/form";
    }

    @PostMapping("/utilisateurs")
    public String creer(@Valid @ModelAttribute("utilisateur") Utilisateur utilisateur, BindingResult resultat,
                        Model model, RedirectAttributes ra) {
        model.addAttribute("roles", Role.values());
        if (resultat.hasErrors()) {
            return "utilisateurs/form";
        }
        try {
            service.creer(utilisateur);
        } catch (BusinessException e) {
            model.addAttribute("erreur", e.getMessage());
            return "utilisateurs/form";
        }
        ra.addFlashAttribute("succes", "Compte créé avec succès.");
        return "redirect:/utilisateurs";
    }

    @PostMapping("/utilisateurs/{id}/basculer")
    public String basculer(@PathVariable Long id, Principal principal, RedirectAttributes ra) {
        try {
            service.basculerActivation(id, principal.getName());
            ra.addFlashAttribute("succes", "Statut du compte modifié.");
        } catch (BusinessException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/utilisateurs";
    }

    @PostMapping("/utilisateurs/{id}/supprimer")
    public String supprimer(@PathVariable Long id, Principal principal, RedirectAttributes ra) {
        try {
            service.supprimer(id, principal.getName());
            ra.addFlashAttribute("succes", "Compte supprimé.");
        } catch (BusinessException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        } catch (DataIntegrityViolationException e) {
            ra.addFlashAttribute("erreur", "Suppression impossible : ce compte a enregistré des ventes. Désactivez-le plutôt.");
        }
        return "redirect:/utilisateurs";
    }

    @GetMapping("/journal")
    public String journal(@RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("page", journalService.lister(Math.max(page, 0)));
        model.addAttribute("base", "/journal");
        return "journal";
    }
}

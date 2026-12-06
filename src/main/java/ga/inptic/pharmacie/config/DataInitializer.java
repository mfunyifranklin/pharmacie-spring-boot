package ga.inptic.pharmacie.config;

import ga.inptic.pharmacie.entity.Role;
import ga.inptic.pharmacie.entity.Utilisateur;
import ga.inptic.pharmacie.repository.UtilisateurRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Crée les comptes de test (un par rôle) au premier démarrage, mots de passe chiffrés en BCrypt. */
@Component
public class DataInitializer implements CommandLineRunner {

    private final UtilisateurRepository repository;
    private final PasswordEncoder encoder;
    private final String mdpAdmin;
    private final String mdpPharmacien;
    private final String mdpVendeur;

    public DataInitializer(UtilisateurRepository repository, PasswordEncoder encoder,
                           @Value("${pharmacie.demo.mdp-admin}") String mdpAdmin,
                           @Value("${pharmacie.demo.mdp-pharmacien}") String mdpPharmacien,
                           @Value("${pharmacie.demo.mdp-vendeur}") String mdpVendeur) {
        this.repository = repository;
        this.encoder = encoder;
        this.mdpAdmin = mdpAdmin;
        this.mdpPharmacien = mdpPharmacien;
        this.mdpVendeur = mdpVendeur;
    }

    @Override
    public void run(String... args) {
        creerSiAbsent("admin", mdpAdmin, "Administrateur Système", Role.ADMIN);
        creerSiAbsent("pharmacien", mdpPharmacien, "Dr Marie Obiang", Role.PHARMACIEN);
        creerSiAbsent("vendeur", mdpVendeur, "Jean Mba", Role.VENDEUR);
    }

    private void creerSiAbsent(String username, String mdp, String nom, Role role) {
        if (repository.findByUsername(username).isEmpty()) {
            Utilisateur u = new Utilisateur();
            u.setUsername(username);
            u.setPassword(encoder.encode(mdp));
            u.setNomComplet(nom);
            u.setRole(role);
            repository.save(u);
        }
    }
}

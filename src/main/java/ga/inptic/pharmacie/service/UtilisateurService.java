package ga.inptic.pharmacie.service;

import ga.inptic.pharmacie.entity.Utilisateur;
import ga.inptic.pharmacie.exception.BusinessException;
import ga.inptic.pharmacie.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class UtilisateurService implements UserDetailsService {

    private final UtilisateurRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final JournalService journalService;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Utilisateur u = repository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur inconnu : " + username));
        return User.withUsername(u.getUsername())
                .password(u.getPassword())
                .roles(u.getRole().name())
                .disabled(!u.isActif())
                .build();
    }

    public List<Utilisateur> tous() {
        return repository.findAll();
    }

    @Transactional
    public Utilisateur creer(Utilisateur u) {
        if (repository.findByUsername(u.getUsername()).isPresent()) {
            throw new BusinessException("Le nom d'utilisateur « " + u.getUsername() + " » est déjà pris.");
        }
        if (u.getPassword().length() < 6) {
            throw new BusinessException("Le mot de passe doit contenir au moins 6 caractères.");
        }
        u.setPassword(passwordEncoder.encode(u.getPassword()));
        Utilisateur saved = repository.save(u);
        journalService.tracer("UTILISATEUR_CREE", saved.getUsername() + " (" + saved.getRole() + ")");
        return saved;
    }

    @Transactional
    public void basculerActivation(Long id, String usernameCourant) {
        Utilisateur u = repository.findById(id).orElseThrow(() -> new NoSuchElementException("Utilisateur introuvable"));
        if (u.getUsername().equals(usernameCourant)) {
            throw new BusinessException("Vous ne pouvez pas désactiver votre propre compte.");
        }
        u.setActif(!u.isActif());
        journalService.tracer(u.isActif() ? "UTILISATEUR_ACTIVE" : "UTILISATEUR_DESACTIVE", u.getUsername());
    }

    @Transactional
    public void supprimer(Long id, String usernameCourant) {
        Utilisateur u = repository.findById(id).orElseThrow(() -> new NoSuchElementException("Utilisateur introuvable"));
        if (u.getUsername().equals(usernameCourant)) {
            throw new BusinessException("Vous ne pouvez pas supprimer votre propre compte.");
        }
        repository.delete(u);
        repository.flush();
        journalService.tracer("UTILISATEUR_SUPPRIME", u.getUsername());
    }
}

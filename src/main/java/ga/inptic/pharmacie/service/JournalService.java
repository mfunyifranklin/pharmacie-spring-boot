package ga.inptic.pharmacie.service;

import ga.inptic.pharmacie.entity.JournalAction;
import ga.inptic.pharmacie.repository.JournalActionRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/** Journalisation des actions importantes : qui, quoi, quand (S8). */
@Service
@RequiredArgsConstructor
public class JournalService {

    private static final Logger LOG = LoggerFactory.getLogger(JournalService.class);

    private final JournalActionRepository repository;

    public void tracer(String action, String details) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String utilisateur = (auth != null && auth.isAuthenticated()) ? auth.getName() : "système";
        JournalAction j = new JournalAction();
        j.setUtilisateur(utilisateur);
        j.setAction(action);
        j.setDetails(details != null && details.length() > 500 ? details.substring(0, 500) : details);
        j.setDateAction(LocalDateTime.now());
        repository.save(j);
        LOG.info("[JOURNAL] {} | {} | {}", utilisateur, action, details);
    }

    public Page<JournalAction> lister(int page) {
        return repository.findAllByOrderByDateActionDesc(PageRequest.of(page, 15));
    }
}

package ga.inptic.pharmacie.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.NoSuchElementException;

/** Gestion centralisée des erreurs (S5). */
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger LOG = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(BusinessException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String regleMetier(BusinessException e, Model model) {
        model.addAttribute("status", 400);
        model.addAttribute("message", e.getMessage());
        return "error";
    }

    @ExceptionHandler({NoSuchElementException.class, NoResourceFoundException.class})
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String introuvable(Exception e, Model model) {
        model.addAttribute("status", 404);
        model.addAttribute("message", "La ressource demandée est introuvable.");
        return "error";
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String erreurInterne(Exception e, Model model) throws Exception {
        if (e instanceof AccessDeniedException) {
            throw e; // laissé à Spring Security (page 403)
        }
        LOG.error("Erreur inattendue", e);
        model.addAttribute("status", 500);
        model.addAttribute("message", "Une erreur inattendue est survenue.");
        return "error";
    }
}

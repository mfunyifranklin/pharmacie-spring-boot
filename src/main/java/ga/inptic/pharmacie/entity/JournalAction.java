package ga.inptic.pharmacie.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/** Journal d'audit : qui, quoi, quand (S8). */
@Entity
@Table(name = "journal_action")
@Getter @Setter @NoArgsConstructor
public class JournalAction {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String utilisateur;

    @Column(nullable = false, length = 50)
    private String action;

    @Column(length = 500)
    private String details;

    @Column(name = "date_action", nullable = false)
    private LocalDateTime dateAction;
}

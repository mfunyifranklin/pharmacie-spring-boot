package ga.inptic.pharmacie.config;

import ga.inptic.pharmacie.entity.*;
import ga.inptic.pharmacie.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Données de démonstration pour la version en ligne (profil « demo », base H2 en mémoire). */
@Component
@Profile("demo")
public class DemoDataInitializer implements CommandLineRunner {

    private final MedicamentRepository medicamentRepository;
    private final LotRepository lotRepository;
    private final FournisseurRepository fournisseurRepository;
    private final OrdonnanceRepository ordonnanceRepository;
    private final ApprovisionnementRepository approvisionnementRepository;

    public DemoDataInitializer(MedicamentRepository medicamentRepository, LotRepository lotRepository,
                               FournisseurRepository fournisseurRepository, OrdonnanceRepository ordonnanceRepository,
                               ApprovisionnementRepository approvisionnementRepository) {
        this.medicamentRepository = medicamentRepository;
        this.lotRepository = lotRepository;
        this.fournisseurRepository = fournisseurRepository;
        this.ordonnanceRepository = ordonnanceRepository;
        this.approvisionnementRepository = approvisionnementRepository;
    }

    @Override
    public void run(String... args) {
        if (medicamentRepository.count() > 0) {
            return;
        }
        Fournisseur gabonPharma = fournisseur("Gabon Pharma Distribution", "011 70 12 34", "contact@gabonpharma.example", "Libreville, Owendo");
        Fournisseur santePlus = fournisseur("Santé Plus Import", "011 74 56 78", "commandes@santeplus.example", "Port-Gentil");
        fournisseur("Pharmacie Centrale du Gabon", "011 72 90 10", "pcg@example.ga", "Libreville, Louis");

        Medicament doliprane = medicament("Paracétamol", "Doliprane 500 mg", "comprimé", "1000", 30, false);
        Medicament advil = medicament("Ibuprofène", "Advil 200 mg", "comprimé", "1500", 20, false);
        Medicament clamoxyl = medicament("Amoxicilline", "Clamoxyl 1 g", "gélule", "3500", 15, true);
        Medicament coartem = medicament("Artéméther/Luméfantrine", "Coartem 20/120", "comprimé", "4500", 20, true);
        Medicament glucophage = medicament("Metformine", "Glucophage 850 mg", "comprimé", "2800", 10, true);
        Medicament ventoline = medicament("Salbutamol", "Ventoline spray", "spray", "3200", 8, true);
        Medicament laroscorbine = medicament("Vitamine C", "Laroscorbine 500 mg", "comprimé", "2000", 15, false);
        Medicament adiaril = medicament("Sels de réhydratation orale", "Adiaril", "sachet", "500", 40, false);

        lot("PARA-A01", doliprane, 20, 40);
        lot("PARA-B02", doliprane, 400, 120);
        lot("IBU-A01", advil, 300, 60);
        lot("AMOX-A01", clamoxyl, 200, 45);
        lot("AMOX-OLD", clamoxyl, -15, 10);   // lot périmé : non vendable (R1)
        lot("COART-A01", coartem, 500, 80);
        lot("METF-A01", glucophage, 25, 6);    // stock bas et péremption proche
        lot("VENT-A01", ventoline, 150, 12);
        lot("VITC-A01", laroscorbine, 250, 70);
        lot("ADIA-A01", adiaril, 600, 25);     // sous le stock minimum

        ordonnance("ORD-2025-001", "Brice Nzamba", "Dr Ondo Mintsa", 0);
        ordonnance("ORD-2025-002", "Sylvie Moukagni", "Dr Essono", 0);
        ordonnance("ORD-2025-003", "Patrick Ndong", "Dr Ondo Mintsa", -2);

        approvisionnement(gabonPharma, doliprane, "PARA-B02", 120, 400, -10);
        approvisionnement(santePlus, coartem, "COART-A01", 80, 500, -7);
    }

    private Fournisseur fournisseur(String nom, String telephone, String email, String adresse) {
        Fournisseur f = new Fournisseur();
        f.setNom(nom);
        f.setTelephone(telephone);
        f.setEmail(email);
        f.setAdresse(adresse);
        return fournisseurRepository.save(f);
    }

    private Medicament medicament(String dci, String nom, String forme, String prix, int stockMinimum, boolean surOrdonnance) {
        Medicament m = new Medicament();
        m.setDci(dci);
        m.setNom(nom);
        m.setForme(forme);
        m.setPrix(new BigDecimal(prix));
        m.setStockMinimum(stockMinimum);
        m.setSurOrdonnance(surOrdonnance);
        return medicamentRepository.save(m);
    }

    private void lot(String numero, Medicament medicament, int joursAvantPeremption, int quantite) {
        Lot l = new Lot();
        l.setNumero(numero);
        l.setMedicament(medicament);
        l.setDatePeremption(LocalDate.now().plusDays(joursAvantPeremption));
        l.setQuantite(quantite);
        lotRepository.save(l);
    }

    private void ordonnance(String numero, String patient, String medecin, int decalageJours) {
        Ordonnance o = new Ordonnance();
        o.setNumero(numero);
        o.setPatient(patient);
        o.setMedecin(medecin);
        o.setDateOrdonnance(LocalDate.now().plusDays(decalageJours));
        ordonnanceRepository.save(o);
    }

    private void approvisionnement(Fournisseur fournisseur, Medicament medicament, String numeroLot,
                                   int quantite, int joursAvantPeremption, int decalageJours) {
        Approvisionnement a = new Approvisionnement();
        a.setFournisseur(fournisseur);
        a.setMedicament(medicament);
        a.setNumeroLot(numeroLot);
        a.setQuantite(quantite);
        a.setDatePeremption(LocalDate.now().plusDays(joursAvantPeremption));
        a.setDateApprovisionnement(LocalDate.now().plusDays(decalageJours));
        approvisionnementRepository.save(a);
    }
}

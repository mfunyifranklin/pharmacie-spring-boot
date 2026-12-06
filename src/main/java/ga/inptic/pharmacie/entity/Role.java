package ga.inptic.pharmacie.entity;

public enum Role {
    ADMIN("Administrateur"), PHARMACIEN("Pharmacien"), VENDEUR("Vendeur");

    private final String libelle;

    Role(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}

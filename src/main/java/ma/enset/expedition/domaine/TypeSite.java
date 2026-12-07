package ma.enset.expedition.domaine;

/** Types de site logistique prevus par l'enonce. */
public enum TypeSite {
    DEPOT("Depot"),
    CENTRE_TRI("Centre de tri"),
    POINT_RELAIS("Point relais");

    private final String libelle;

    TypeSite(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}

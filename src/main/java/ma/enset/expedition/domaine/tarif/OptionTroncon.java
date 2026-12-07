package ma.enset.expedition.domaine.tarif;

/** Options cumulables pouvant etre ajoutees dynamiquement a un troncon. */
public enum OptionTroncon {
    SUIVI_RENFORCE("Suivi renforce", "3.00"),
    MANUTENTION_SPECIALE("Manutention speciale", "7.00");

    private final String libelle;
    private final java.math.BigDecimal montant;

    OptionTroncon(String libelle, String montant) {
        this.libelle = libelle;
        this.montant = new java.math.BigDecimal(montant);
    }

    public String getLibelle() {
        return libelle;
    }

    public java.math.BigDecimal getMontant() {
        return montant;
    }
}

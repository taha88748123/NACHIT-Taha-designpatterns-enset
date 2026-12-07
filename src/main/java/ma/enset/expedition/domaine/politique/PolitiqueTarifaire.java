package ma.enset.expedition.domaine.politique;

import java.math.BigDecimal;

/** Politique tarifaire interchangeable d'un troncon (pattern Strategy). */
public interface PolitiqueTarifaire {

    /**
     * Calcule le prix d'un troncon.
     *
     * @param poidsKg poids du colis en kilogrammes
     * @param distanceKm distance du troncon en kilometres
     * @return montant en dirhams, arrondi par l'appelant si necessaire
     */
    BigDecimal calculer(BigDecimal poidsKg, BigDecimal distanceKm);

    default String getNom() {
        return getClass().getSimpleName();
    }
}

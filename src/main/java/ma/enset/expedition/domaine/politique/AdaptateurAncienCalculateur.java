package ma.enset.expedition.domaine.politique;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Adaptateur (pattern Adapter) entre l'ancien calculateur et notre interface
 * PolitiqueTarifaire.
 *
 * Conversion des unites :
 * - kilogrammes -> grammes, arrondi au gramme le plus proche ;
 * - centimes -> dirhams, en conservant deux decimales.
 */
public final class AdaptateurAncienCalculateur implements PolitiqueTarifaire {

    private final AncienCalculateur ancienCalculateur;

    public AdaptateurAncienCalculateur(AncienCalculateur ancienCalculateur) {
        if (ancienCalculateur == null) {
            throw new IllegalArgumentException("L'ancien calculateur est obligatoire.");
        }
        this.ancienCalculateur = ancienCalculateur;
    }

    @Override
    public BigDecimal calculer(BigDecimal poidsKg, BigDecimal distanceKm) {
        if (poidsKg == null || poidsKg.signum() <= 0) {
            throw new IllegalArgumentException("Le poids doit etre strictement positif.");
        }
        if (distanceKm == null || distanceKm.signum() <= 0) {
            throw new IllegalArgumentException("La distance doit etre strictement positive.");
        }

        int grammes = poidsKg
                .multiply(BigDecimal.valueOf(1000))
                .setScale(0, RoundingMode.HALF_UP)
                .intValueExact();

        int centimes = ancienCalculateur.prixCentimes(grammes, distanceKm.doubleValue());
        return BigDecimal.valueOf(centimes, 2);
    }

    @Override
    public String getNom() {
        return "Ancien calculateur (adapte)";
    }
}

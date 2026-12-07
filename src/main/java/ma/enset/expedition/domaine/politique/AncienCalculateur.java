package ma.enset.expedition.domaine.politique;

/**
 * Ancien calculateur de l'entreprise. Son API historique exprime le poids en
 * grammes et le prix en centimes de dirham. Il est conserve tel quel.
 */
public class AncienCalculateur {

    /**
     * Ancienne formule, volontairement exprimee en centimes.
     * 500 centimes de base, 8 centimes par km et 150 centimes par kg.
     */
    public int prixCentimes(int poidsGrammes, double distanceKm) {
        if (poidsGrammes <= 0) {
            throw new IllegalArgumentException("Le poids en grammes doit etre strictement positif.");
        }
        if (distanceKm <= 0) {
            throw new IllegalArgumentException("La distance doit etre strictement positive.");
        }
        double centimes = 500 + 8 * distanceKm + 150 * (poidsGrammes / 1000.0);
        return (int) Math.round(centimes);
    }
}

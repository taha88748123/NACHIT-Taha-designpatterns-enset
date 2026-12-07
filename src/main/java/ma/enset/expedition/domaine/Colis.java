package ma.enset.expedition.domaine;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Colis transporte par une expedition. La reference et le poids en kilogrammes
 * sont obligatoires et le poids doit etre strictement positif.
 */
public final class Colis {

    private final String reference;
    private final BigDecimal poidsKg;

    public Colis(String reference, BigDecimal poidsKg) {
        if (reference == null || reference.isBlank()) {
            throw new IllegalArgumentException("La reference du colis est obligatoire.");
        }
        if (poidsKg == null || poidsKg.signum() <= 0) {
            throw new IllegalArgumentException("Le poids du colis doit etre strictement positif.");
        }
        this.reference = reference.trim();
        this.poidsKg = poidsKg;
    }

    public String getReference() {
        return reference;
    }

    public BigDecimal getPoidsKg() {
        return poidsKg;
    }

    @Override
    public boolean equals(Object autre) {
        if (this == autre) {
            return true;
        }
        if (!(autre instanceof Colis colis)) {
            return false;
        }
        return reference.equals(colis.reference) && poidsKg.compareTo(colis.poidsKg) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(reference, poidsKg.stripTrailingZeros());
    }

    @Override
    public String toString() {
        return "Colis{" + reference + ", " + poidsKg + " kg}";
    }
}

package ma.enset.expedition.domaine.tarif;

import java.math.BigDecimal;
import java.util.Objects;
import ma.enset.expedition.domaine.politique.PolitiqueTarifaire;

/** Cout de base d'un troncon, calcule par sa politique tarifaire. */
public final class TarifDeBase implements ComposantTarifable {

    private final PolitiqueTarifaire politique;
    private final BigDecimal poidsKg;
    private final BigDecimal distanceKm;

    public TarifDeBase(PolitiqueTarifaire politique, BigDecimal poidsKg, BigDecimal distanceKm) {
        this.politique = Objects.requireNonNull(politique, "La politique tarifaire est obligatoire.");
        this.poidsKg = Objects.requireNonNull(poidsKg, "Le poids est obligatoire.");
        this.distanceKm = Objects.requireNonNull(distanceKm, "La distance est obligatoire.");
    }

    @Override
    public BigDecimal cout() {
        return politique.calculer(poidsKg, distanceKm);
    }
}

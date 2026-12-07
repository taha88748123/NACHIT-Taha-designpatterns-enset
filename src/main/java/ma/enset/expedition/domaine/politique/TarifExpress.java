package ma.enset.expedition.domaine.politique;

import java.math.BigDecimal;

/** Tarif express : 10 + 0,12 x distance + 2 x poids. */
public final class TarifExpress implements PolitiqueTarifaire {

    private static final BigDecimal FIXE = new BigDecimal("10");
    private static final BigDecimal PAR_KM = new BigDecimal("0.12");
    private static final BigDecimal PAR_KG = new BigDecimal("2");

    @Override
    public BigDecimal calculer(BigDecimal poidsKg, BigDecimal distanceKm) {
        return FIXE
                .add(PAR_KM.multiply(distanceKm))
                .add(PAR_KG.multiply(poidsKg));
    }

    @Override
    public String getNom() {
        return "Express";
    }
}

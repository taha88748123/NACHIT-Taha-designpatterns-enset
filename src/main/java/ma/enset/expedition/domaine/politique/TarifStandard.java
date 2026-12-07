package ma.enset.expedition.domaine.politique;

import java.math.BigDecimal;

/** Tarif standard : 5 + 0,08 x distance + 1,50 x poids. */
public final class TarifStandard implements PolitiqueTarifaire {

    private static final BigDecimal FIXE = new BigDecimal("5");
    private static final BigDecimal PAR_KM = new BigDecimal("0.08");
    private static final BigDecimal PAR_KG = new BigDecimal("1.50");

    @Override
    public BigDecimal calculer(BigDecimal poidsKg, BigDecimal distanceKm) {
        return FIXE
                .add(PAR_KM.multiply(distanceKm))
                .add(PAR_KG.multiply(poidsKg));
    }

    @Override
    public String getNom() {
        return "Standard";
    }
}

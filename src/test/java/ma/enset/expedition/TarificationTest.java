package ma.enset.expedition;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import ma.enset.expedition.domaine.Expedition;
import ma.enset.expedition.domaine.Troncon;
import ma.enset.expedition.domaine.politique.AdaptateurAncienCalculateur;
import ma.enset.expedition.domaine.politique.AncienCalculateur;
import ma.enset.expedition.domaine.politique.TarifExpress;
import ma.enset.expedition.domaine.politique.TarifStandard;
import org.junit.jupiter.api.Test;

class TarificationTest {

    @Test
    void formuleStandard() {
        Troncon troncon = Fixtures.troncon(Fixtures.depot(), Fixtures.tri(), "10",
                new TarifStandard());
        // 5 + 0,08 x 10 + 1,50 x 2 = 8,80 DH
        assertEquals(new BigDecimal("8.80"), troncon.cout(Fixtures.bd("2")));
    }

    @Test
    void formuleExpress() {
        Troncon troncon = Fixtures.troncon(Fixtures.depot(), Fixtures.tri(), "10",
                new TarifExpress());
        // 10 + 0,12 x 10 + 2 x 2 = 15,20 DH
        assertEquals(new BigDecimal("15.20"), troncon.cout(Fixtures.bd("2")));
    }

    @Test
    void remplacementDeStrategieSansModifierTroncon() {
        Troncon troncon = Fixtures.troncon(Fixtures.depot(), Fixtures.tri(), "10",
                new TarifStandard());
        assertEquals(new BigDecimal("8.80"), troncon.cout(Fixtures.bd("2")));

        troncon.changerPolitique(new TarifExpress());

        assertEquals(new BigDecimal("15.20"), troncon.cout(Fixtures.bd("2")));
        assertTrue(troncon.getPolitique() instanceof TarifExpress);
    }

    @Test
    void adaptateurArronditAuGrammeEtConvertitLesCentimes() {
        AncienCalculateur ancien = new AncienCalculateur() {
            @Override
            public int prixCentimes(int poidsGrammes, double distanceKm) {
                assertEquals(1235, poidsGrammes);
                assertEquals(10.0, distanceKm);
                return 1234;
            }
        };

        AdaptateurAncienCalculateur adaptateur = new AdaptateurAncienCalculateur(ancien);
        assertEquals(new BigDecimal("12.34"),
                adaptateur.calculer(Fixtures.bd("1.2345"), Fixtures.bd("10")));
    }

    @Test
    void adaptateurEquivautAuTarifStandardAvecUnAncienCalculateurStandard() {
        AdaptateurAncienCalculateur adaptateur =
                new AdaptateurAncienCalculateur(new AncienCalculateur());

        assertEquals(new BigDecimal("8.80"),
                adaptateur.calculer(Fixtures.bd("2"), Fixtures.bd("10")));
    }

    @Test
    void coutTotalEstLaSommeDesTroncons() {
        Expedition expedition = new Expedition(Fixtures.colis());
        Troncon premier = Fixtures.troncon(Fixtures.depot(), Fixtures.tri(), "10",
                new TarifStandard());
        Troncon second = Fixtures.troncon(Fixtures.tri(), Fixtures.relais(), "25",
                new TarifExpress());
        expedition.ajouterTroncon(premier);
        expedition.ajouterTroncon(second);

        // 8,80 + (10 + 0,12 x 25 + 2 x 2) = 8,80 + 17,00 = 25,80 DH
        assertEquals(new BigDecimal("25.80"), expedition.estimerCout());
    }
}

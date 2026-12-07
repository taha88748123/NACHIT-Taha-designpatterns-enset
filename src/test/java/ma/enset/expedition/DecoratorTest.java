package ma.enset.expedition;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import ma.enset.expedition.domaine.Troncon;
import ma.enset.expedition.domaine.politique.TarifStandard;
import ma.enset.expedition.domaine.tarif.OptionTroncon;
import ma.enset.expedition.domaine.tarif.SuiviRenforce;
import ma.enset.expedition.domaine.tarif.TarifDeBase;
import org.junit.jupiter.api.Test;

class DecoratorTest {

    @Test
    void suiviRenforceAjouteExactementTroisDh() {
        Troncon troncon = Fixtures.troncon(Fixtures.depot(), Fixtures.tri(), "10",
                new TarifStandard());
        BigDecimal base = troncon.cout(Fixtures.bd("2"));

        troncon.ajouterOption(OptionTroncon.SUIVI_RENFORCE);

        assertEquals(0, troncon.cout(Fixtures.bd("2")).subtract(base).compareTo(
                Fixtures.bd("3")));
        assertEquals(new BigDecimal("11.80"), troncon.cout(Fixtures.bd("2")));
    }

    @Test
    void manutentionSpecialeAjouteExactementSeptDh() {
        Troncon troncon = Fixtures.troncon(Fixtures.depot(), Fixtures.tri(), "10",
                new TarifStandard());
        BigDecimal base = troncon.cout(Fixtures.bd("2"));

        troncon.ajouterOption(OptionTroncon.MANUTENTION_SPECIALE);

        assertEquals(0, troncon.cout(Fixtures.bd("2")).subtract(base).compareTo(
                Fixtures.bd("7")));
        assertEquals(new BigDecimal("15.80"), troncon.cout(Fixtures.bd("2")));
    }

    @Test
    void lesDeuxOptionsCumuleesAjoutentDixDh() {
        Troncon troncon = Fixtures.troncon(Fixtures.depot(), Fixtures.tri(), "10",
                new TarifStandard());
        BigDecimal base = troncon.cout(Fixtures.bd("2"));

        troncon.ajouterOption(OptionTroncon.SUIVI_RENFORCE);
        troncon.ajouterOption(OptionTroncon.MANUTENTION_SPECIALE);

        assertEquals(new BigDecimal("18.80"), troncon.cout(Fixtures.bd("2")));
        assertEquals(0, troncon.cout(Fixtures.bd("2")).subtract(base).compareTo(
                Fixtures.bd("10")));
    }

    @Test
    void retraitOptionRestaureLePrixDeBase() {
        Troncon troncon = Fixtures.troncon(Fixtures.depot(), Fixtures.tri(), "10",
                new TarifStandard());
        troncon.ajouterOption(OptionTroncon.SUIVI_RENFORCE);
        assertTrue(troncon.possedeOption(OptionTroncon.SUIVI_RENFORCE));

        troncon.retirerOption(OptionTroncon.SUIVI_RENFORCE);

        assertFalse(troncon.possedeOption(OptionTroncon.SUIVI_RENFORCE));
        assertEquals(new BigDecimal("8.80"), troncon.cout(Fixtures.bd("2")));
    }

    @Test
    void decorateurNeModifiePasLeComposantDeBase() {
        TarifDeBase base = new TarifDeBase(new TarifStandard(), Fixtures.bd("2"),
                Fixtures.bd("10"));
        SuiviRenforce decore = new SuiviRenforce(base);

        assertEquals(new BigDecimal("8.80"), base.cout());
        assertEquals(new BigDecimal("11.80"), decore.cout());
    }
}

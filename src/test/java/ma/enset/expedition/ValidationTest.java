package ma.enset.expedition;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import ma.enset.expedition.domaine.Colis;
import ma.enset.expedition.domaine.Expedition;
import ma.enset.expedition.domaine.ItineraireInvalideException;
import ma.enset.expedition.domaine.Troncon;
import org.junit.jupiter.api.Test;

class ValidationTest {

    @Test
    void colisAvecPoidsPositifAccepte() {
        assertDoesNotThrow(() -> new Colis("COL-001", Fixtures.bd("0.250")));
    }

    @Test
    void colisAvecPoidsNulRefuse() {
        assertThrows(IllegalArgumentException.class,
                () -> new Colis("COL-001", BigDecimal.ZERO));
    }

    @Test
    void colisAvecPoidsNegatifRefuse() {
        assertThrows(IllegalArgumentException.class,
                () -> new Colis("COL-001", Fixtures.bd("-1")));
    }

    @Test
    void colisAvecReferenceVideRefuse() {
        assertThrows(IllegalArgumentException.class,
                () -> new Colis("  ", Fixtures.bd("1")));
    }

    @Test
    void distancePositiveAcceptee() {
        assertDoesNotThrow(() -> Fixtures.troncon(Fixtures.depot(), Fixtures.tri(), "0.001"));
    }

    @Test
    void distanceNulleRefusee() {
        assertThrows(IllegalArgumentException.class,
                () -> Fixtures.troncon(Fixtures.depot(), Fixtures.tri(), "0"));
    }

    @Test
    void distanceNegativeRefusee() {
        assertThrows(IllegalArgumentException.class,
                () -> Fixtures.troncon(Fixtures.depot(), Fixtures.tri(), "-12"));
    }

    @Test
    void itineraireContinuAccepte() {
        Expedition expedition = Fixtures.expeditionValide();
        assertEquals(2, expedition.getItineraire().size());
        assertDoesNotThrow(expedition::verifierItineraire);
    }

    @Test
    void itineraireDiscontinuRefuseEtInchange() {
        Expedition expedition = new Expedition(Fixtures.colis());
        expedition.ajouterTroncon(Fixtures.troncon(Fixtures.depot(), Fixtures.tri(), "10"));

        Troncon discontinu = Fixtures.troncon(
                new ma.enset.expedition.domaine.Site("AUTRE", "Autre site",
                        ma.enset.expedition.domaine.TypeSite.DEPOT),
                Fixtures.relais(), "5");

        assertThrows(ItineraireInvalideException.class,
                () -> expedition.ajouterTroncon(discontinu));
        assertEquals(1, expedition.getItineraire().size());
    }

    @Test
    void itineraireVideInvalide() {
        Expedition expedition = new Expedition(Fixtures.colis());
        assertThrows(ItineraireInvalideException.class, expedition::estimerCout);
        assertThrows(ItineraireInvalideException.class, expedition::verifierItineraire);
    }
}

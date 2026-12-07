package ma.enset.expedition;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import ma.enset.expedition.domaine.Expedition;
import ma.enset.expedition.domaine.ItineraireInvalideException;
import ma.enset.expedition.domaine.Troncon;
import ma.enset.expedition.domaine.TransitionInterditeException;
import org.junit.jupiter.api.Test;

class EtatExpeditionTest {

    @Test
    void etatInitialEstPreparation() {
        Expedition expedition = new Expedition(Fixtures.colis());
        assertEquals("Preparation", expedition.getEtat());
    }

    @Test
    void modificationAutoriseeEnPreparation() {
        Expedition expedition = new Expedition(Fixtures.colis());
        expedition.ajouterTroncon(Fixtures.troncon(Fixtures.depot(), Fixtures.tri(), "10"));

        assertEquals("Preparation", expedition.getEtat());
        assertEquals(1, expedition.getItineraire().size());
    }

    @Test
    void expedierAvecItineraireValidePasseEnTransit() {
        Expedition expedition = Fixtures.expeditionValide();

        expedition.expedier();

        assertEquals("En transit", expedition.getEtat());
    }

    @Test
    void expedierAvecItineraireVideRefuseEtGardePreparation() {
        Expedition expedition = new Expedition(Fixtures.colis());

        assertThrows(ItineraireInvalideException.class, expedition::expedier);

        assertEquals("Preparation", expedition.getEtat());
    }

    @Test
    void confirmationImpossibleDepuisPreparation() {
        Expedition expedition = Fixtures.expeditionValide();

        assertThrows(TransitionInterditeException.class, expedition::confirmerLivraison);

        assertEquals("Preparation", expedition.getEtat());
    }

    @Test
    void confirmationDepuisTransitPasseALivree() {
        Expedition expedition = Fixtures.expeditionValide();
        expedition.expedier();

        expedition.confirmerLivraison();

        assertEquals("Livree", expedition.getEtat());
    }

    @Test
    void modificationInterditeEnTransit() {
        Expedition expedition = Fixtures.expeditionValide();
        expedition.expedier();
        int tailleAvant = expedition.getItineraire().size();

        assertThrows(TransitionInterditeException.class,
                () -> expedition.modifierItineraire(
                        java.util.List.of(Fixtures.troncon(Fixtures.depot(), Fixtures.tri(), "10"))));

        assertEquals("En transit", expedition.getEtat());
        assertEquals(tailleAvant, expedition.getItineraire().size());
    }

    @Test
    void modificationEtExpeditionInterditesApresLivraison() {
        Expedition expedition = Fixtures.expeditionValide();
        expedition.expedier();
        expedition.confirmerLivraison();

        assertThrows(TransitionInterditeException.class,
                () -> expedition.modifierItineraire(
                        java.util.List.of(Fixtures.troncon(Fixtures.depot(), Fixtures.tri(), "10"))));
        assertThrows(TransitionInterditeException.class, expedition::expedier);
        assertEquals("Livree", expedition.getEtat());
    }

    @Test
    void deuxiemeExpeditionRefusee() {
        Expedition expedition = Fixtures.expeditionValide();
        expedition.expedier();

        assertThrows(TransitionInterditeException.class, expedition::expedier);

        assertEquals("En transit", expedition.getEtat());
    }
}

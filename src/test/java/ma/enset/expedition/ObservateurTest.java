package ma.enset.expedition;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ma.enset.expedition.domaine.Expedition;
import ma.enset.expedition.domaine.ItineraireInvalideException;
import ma.enset.expedition.domaine.observation.ServiceInformationClient;
import ma.enset.expedition.domaine.observation.TableauDeBord;
import org.junit.jupiter.api.Test;

class ObservateurTest {

    @Test
    void abonneRecoitNotificationApresTransitionReussie() {
        Expedition expedition = Fixtures.expeditionValide();
        TableauDeBord tableau = new TableauDeBord();
        ServiceInformationClient client = new ServiceInformationClient();
        expedition.abonner(tableau);
        expedition.abonner(client);

        expedition.expedier();

        assertEquals(1, tableau.getMessages().size());
        assertEquals(1, client.getMessages().size());
        assertTrue(client.getMessages().get(0).contains("COL-001"));
        assertTrue(client.getMessages().get(0).contains("En transit"));
    }

    @Test
    void desabonneNeRecoitPlusDeNotification() {
        Expedition expedition = Fixtures.expeditionValide();
        TableauDeBord tableau = new TableauDeBord();
        ServiceInformationClient client = new ServiceInformationClient();
        expedition.abonner(tableau);
        expedition.abonner(client);

        expedition.expedier();
        expedition.desabonner(tableau);
        expedition.confirmerLivraison();

        assertEquals(1, tableau.getMessages().size());
        assertEquals(2, client.getMessages().size());
        assertEquals(1, expedition.nombreAbonnes());
    }

    @Test
    void transitionRefuseeNeDeclenchePasDeNotification() {
        Expedition expedition = new Expedition(Fixtures.colis());
        TableauDeBord tableau = new TableauDeBord();
        expedition.abonner(tableau);

        assertThrows(ItineraireInvalideException.class, expedition::expedier);

        assertTrue(tableau.getMessages().isEmpty());
        assertEquals("Preparation", expedition.getEtat());
    }
}

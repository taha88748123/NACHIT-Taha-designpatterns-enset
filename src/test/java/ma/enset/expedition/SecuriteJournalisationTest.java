package ma.enset.expedition;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import ma.enset.expedition.application.AccesRefuseException;
import ma.enset.expedition.application.ApplicationExpedition;
import ma.enset.expedition.application.Role;
import ma.enset.expedition.application.ServiceExpedition;
import ma.enset.expedition.application.Utilisateur;
import ma.enset.expedition.aspect.JournalEnMemoire;
import ma.enset.expedition.domaine.Expedition;
import ma.enset.expedition.domaine.Troncon;
import ma.enset.expedition.domaine.observation.TableauDeBord;
import org.junit.jupiter.api.Test;

class SecuriteJournalisationTest {

    @Test
    void agentPeutExpedierEtConfirmer() {
        JournalEnMemoire journal = new JournalEnMemoire();
        ServiceExpedition service = ApplicationExpedition.creerService(journal);
        Expedition expedition = expeditionValide(service);
        Utilisateur agent = new Utilisateur("agent.martin", Role.AGENT);

        service.expedier(agent, expedition);
        service.confirmerLivraison(agent, expedition);

        assertEquals("Livree", service.etat(expedition));
        assertTrue(journal.getTexte().contains("expedier -> SUCCES"));
        assertTrue(journal.getTexte().contains("confirmerLivraison -> SUCCES"));
    }

    @Test
    void utilisateurSansRoleAgentEstRefuseSansChangementDetat() {
        JournalEnMemoire journal = new JournalEnMemoire();
        ServiceExpedition service = ApplicationExpedition.creerService(journal);
        Expedition expedition = expeditionValide(service);
        TableauDeBord tableau = new TableauDeBord();
        service.abonner(expedition, tableau);
        Utilisateur client = new Utilisateur("client.dupont", Role.CLIENT);

        AccesRefuseException exception = assertThrows(AccesRefuseException.class,
                () -> service.expedier(client, expedition));

        assertTrue(exception.getMessage().contains("AGENT"));
        assertEquals("Preparation", service.etat(expedition));
        assertTrue(tableau.getMessages().isEmpty());
        assertTrue(journal.getTexte().contains("expedier -> EXCEPTION"));
        assertTrue(journal.getTexte().contains("AccesRefuseException"));
    }

    @Test
    void refusDeConfirmationNeChangePasLetat() {
        JournalEnMemoire journal = new JournalEnMemoire();
        ServiceExpedition service = ApplicationExpedition.creerService(journal);
        Expedition expedition = expeditionValide(service);
        Utilisateur agent = new Utilisateur("agent.martin", Role.AGENT);
        Utilisateur client = new Utilisateur("client.dupont", Role.CLIENT);
        service.expedier(agent, expedition);

        assertThrows(AccesRefuseException.class,
                () -> service.confirmerLivraison(client, expedition));

        assertEquals("En transit", service.etat(expedition));
        assertTrue(journal.getTexte().contains("confirmerLivraison -> EXCEPTION"));
    }

    @Test
    void journalContientSuccesEtException() {
        JournalEnMemoire journal = new JournalEnMemoire();
        ServiceExpedition service = ApplicationExpedition.creerService(journal);

        service.creerColis("COL-002", Fixtures.bd("1.5"));
        assertThrows(IllegalArgumentException.class,
                () -> service.creerColis("", Fixtures.bd("1")));

        List<String> entrees = journal.getEntrees();
        assertTrue(entrees.stream().anyMatch(e -> e.startsWith("creerColis -> SUCCES")));
        assertTrue(entrees.stream().anyMatch(e -> e.startsWith("creerColis -> EXCEPTION")));
    }

    private static Expedition expeditionValide(ServiceExpedition service) {
        Expedition expedition = service.creerExpedition(
                service.creerColis("COL-001", Fixtures.bd("2")));
        Troncon premier = service.creerTroncon(Fixtures.depot(), Fixtures.tri(),
                Fixtures.bd("10"), new ma.enset.expedition.domaine.politique.TarifStandard());
        Troncon second = service.creerTroncon(Fixtures.tri(), Fixtures.relais(),
                Fixtures.bd("25"), new ma.enset.expedition.domaine.politique.TarifStandard());
        service.ajouterTroncon(expedition, premier);
        service.ajouterTroncon(expedition, second);
        return expedition;
    }
}

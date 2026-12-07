package ma.enset.expedition.demo;

import java.math.BigDecimal;
import java.util.List;
import ma.enset.expedition.application.ApplicationExpedition;
import ma.enset.expedition.application.Role;
import ma.enset.expedition.application.ServiceExpedition;
import ma.enset.expedition.application.Utilisateur;
import ma.enset.expedition.aspect.JournalEnMemoire;
import ma.enset.expedition.domaine.Colis;
import ma.enset.expedition.domaine.Expedition;
import ma.enset.expedition.domaine.Site;
import ma.enset.expedition.domaine.Troncon;
import ma.enset.expedition.domaine.TypeSite;
import ma.enset.expedition.domaine.observation.ServiceInformationClient;
import ma.enset.expedition.domaine.observation.TableauDeBord;
import ma.enset.expedition.domaine.politique.AdaptateurAncienCalculateur;
import ma.enset.expedition.domaine.politique.AncienCalculateur;
import ma.enset.expedition.domaine.politique.TarifExpress;
import ma.enset.expedition.domaine.politique.TarifStandard;
import ma.enset.expedition.domaine.tarif.OptionTroncon;
import ma.enset.expedition.domaine.tarif.TarifDeBase;

/** Scenario de demonstration executable avec mvn exec:java. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        JournalEnMemoire journal = new JournalEnMemoire();
        ServiceExpedition service = ApplicationExpedition.creerService(journal);

        Site depot = service.creerSite("DEP-MOH", "Depot Mohammedia", TypeSite.DEPOT);
        Site tri = service.creerSite("TRI-CAS", "Centre de tri Casablanca", TypeSite.CENTRE_TRI);
        Site relais = service.creerSite("REL-RAB", "Point relais Rabat", TypeSite.POINT_RELAIS);
        Colis colis = service.creerColis("COL-2026-001", bd("2"));

        Troncon troncon1 = service.creerTroncon(depot, tri, bd("10"), new TarifStandard());
        Troncon troncon2 = service.creerTroncon(tri, relais, bd("25"), new TarifExpress());
        troncon1.ajouterOption(OptionTroncon.SUIVI_RENFORCE);
        troncon2.ajouterOption(OptionTroncon.MANUTENTION_SPECIALE);

        Expedition expedition = service.creerExpedition(colis);
        service.ajouterTroncon(expedition, troncon1);
        service.ajouterTroncon(expedition, troncon2);

        TableauDeBord tableauDeBord = new TableauDeBord();
        ServiceInformationClient informationClient = new ServiceInformationClient();
        service.abonner(expedition, tableauDeBord);
        service.abonner(expedition, informationClient);

        titre("1. Tarification des troncons");
        System.out.println("Troncon 1 Standard, 10 km, 2 kg : "
                + dh(new TarifStandard().calculer(bd("2"), bd("10"))) + " DH");
        System.out.println("Troncon 1 avec suivi renforce : "
                + dh(new TarifDeBase(troncon1.getPolitique(), bd("2"), bd("10")).cout()
                        .add(bd("3"))) + " DH");
        System.out.println("Troncon 2 Express, 25 km, 2 kg : "
                + dh(new TarifExpress().calculer(bd("2"), bd("25"))) + " DH");
        System.out.println("Troncon 2 avec manutention speciale : "
                + dh(new TarifDeBase(troncon2.getPolitique(), bd("2"), bd("25")).cout()
                        .add(bd("7"))) + " DH");

        AdaptateurAncienCalculateur adaptateur =
                new AdaptateurAncienCalculateur(new AncienCalculateur());
        System.out.println("Ancien calculateur adapte (2 kg, 10 km) : "
                + dh(adaptateur.calculer(bd("2"), bd("10"))) + " DH");

        titre("2. Cout total de l'expedition");
        System.out.println("Options du troncon 1 : " + troncon1.getOptions());
        System.out.println("Options du troncon 2 : " + troncon2.getOptions());
        System.out.println("Cout total : " + dh(service.estimerCout(expedition)) + " DH");

        titre("3. Cycle de vie et notifications");
        System.out.println("Etat initial : " + service.etat(expedition));

        Utilisateur client = new Utilisateur("client.dupont", Role.CLIENT);
        Utilisateur agent = new Utilisateur("agent.martin", Role.AGENT);

        refuser(() -> service.expedier(client, expedition),
                "client.dupont tente d'expedier");
        System.out.println("Etat apres refus : " + service.etat(expedition));
        System.out.println("Notifications recues : " + informationClient.getMessages().size());

        service.expedier(agent, expedition);
        System.out.println("Etat apres expedier(agent) : " + service.etat(expedition));
        afficherNotifications(tableauDeBord, informationClient);

        refuser(() -> service.confirmerLivraison(client, expedition),
                "client.dupont tente de confirmer la livraison");
        System.out.println("Etat apres refus : " + service.etat(expedition));

        service.confirmerLivraison(agent, expedition);
        System.out.println("Etat apres confirmerLivraison(agent) : " + service.etat(expedition));
        afficherNotifications(tableauDeBord, informationClient);

        refuser(() -> service.modifierItineraire(expedition, List.of(troncon1)),
                "modification de l'itineraire d'une expedition livree");
        System.out.println("Etat final : " + service.etat(expedition));

        titre("4. Journal des appels (extrait)");
        journal.getEntrees().stream()
                .filter(ligne -> ligne.startsWith("expedier")
                        || ligne.startsWith("confirmerLivraison")
                        || ligne.startsWith("estimerCout")
                        || ligne.startsWith("ajouterTroncon")
                        || ligne.startsWith("modifierItineraire"))
                .forEach(ligne -> System.out.println("  " + ligne));

        System.out.println();
        System.out.println("Nombre total d'entrees journalisees : " + journal.taille());
    }

    private static BigDecimal bd(String valeur) {
        return new BigDecimal(valeur);
    }

    private static String dh(BigDecimal montant) {
        return montant.setScale(2, java.math.RoundingMode.HALF_UP).toPlainString();
    }

    private static void titre(String texte) {
        System.out.println();
        System.out.println("=== " + texte + " ===");
    }

    private static void afficherNotifications(TableauDeBord tableauDeBord,
                                              ServiceInformationClient informationClient) {
        System.out.println("  Tableau de bord : " + tableauDeBord.getMessages());
        System.out.println("  Information client : " + informationClient.getMessages());
    }

    private static void refuser(Runnable action, String description) {
        try {
            action.run();
            System.out.println("  [ERREUR] " + description + " : aucune exception !");
        } catch (RuntimeException e) {
            System.out.println("  [REFUS] " + description + " -> "
                    + e.getClass().getSimpleName() + " : " + e.getMessage());
        }
    }
}

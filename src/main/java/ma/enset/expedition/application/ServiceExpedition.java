package ma.enset.expedition.application;

import java.math.BigDecimal;
import java.util.List;
import ma.enset.expedition.domaine.Colis;
import ma.enset.expedition.domaine.Expedition;
import ma.enset.expedition.domaine.Site;
import ma.enset.expedition.domaine.Troncon;
import ma.enset.expedition.domaine.TypeSite;
import ma.enset.expedition.domaine.observation.ObservateurExpedition;
import ma.enset.expedition.domaine.politique.PolitiqueTarifaire;

/**
 * Point d'entree applicatif du modele. Les aspects de journalisation et de
 * securite interceptent les appels a cette interface.
 */
public interface ServiceExpedition {

    Colis creerColis(String reference, BigDecimal poidsKg);

    Site creerSite(String code, String nom, TypeSite type);

    Troncon creerTroncon(Site depart, Site arrivee, BigDecimal distanceKm,
                         PolitiqueTarifaire politique);

    Expedition creerExpedition(Colis colis);

    void modifierItineraire(Expedition expedition, List<Troncon> itineraire);

    void ajouterTroncon(Expedition expedition, Troncon troncon);

    BigDecimal estimerCout(Expedition expedition);

    void expedier(Utilisateur utilisateur, Expedition expedition);

    void confirmerLivraison(Utilisateur utilisateur, Expedition expedition);

    void abonner(Expedition expedition, ObservateurExpedition observateur);

    void desabonner(Expedition expedition, ObservateurExpedition observateur);

    String etat(Expedition expedition);
}

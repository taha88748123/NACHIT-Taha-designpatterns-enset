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

/** Implementation concrete du service, sans logique transversale. */
public class ServiceExpeditionImpl implements ServiceExpedition {

    @Override
    public Colis creerColis(String reference, BigDecimal poidsKg) {
        return new Colis(reference, poidsKg);
    }

    @Override
    public Site creerSite(String code, String nom, TypeSite type) {
        return new Site(code, nom, type);
    }

    @Override
    public Troncon creerTroncon(Site depart, Site arrivee, BigDecimal distanceKm,
                                PolitiqueTarifaire politique) {
        return new Troncon(depart, arrivee, distanceKm, politique);
    }

    @Override
    public Expedition creerExpedition(Colis colis) {
        return new Expedition(colis);
    }

    @Override
    public void modifierItineraire(Expedition expedition, List<Troncon> itineraire) {
        expedition.modifierItineraire(itineraire);
    }

    @Override
    public void ajouterTroncon(Expedition expedition, Troncon troncon) {
        expedition.ajouterTroncon(troncon);
    }

    @Override
    public BigDecimal estimerCout(Expedition expedition) {
        return expedition.estimerCout();
    }

    @Override
    public void expedier(Utilisateur utilisateur, Expedition expedition) {
        expedition.expedier();
    }

    @Override
    public void confirmerLivraison(Utilisateur utilisateur, Expedition expedition) {
        expedition.confirmerLivraison();
    }

    @Override
    public void abonner(Expedition expedition, ObservateurExpedition observateur) {
        expedition.abonner(observateur);
    }

    @Override
    public void desabonner(Expedition expedition, ObservateurExpedition observateur) {
        expedition.desabonner(observateur);
    }

    @Override
    public String etat(Expedition expedition) {
        return expedition.getEtat();
    }
}

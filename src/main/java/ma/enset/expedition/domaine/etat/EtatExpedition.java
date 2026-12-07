package ma.enset.expedition.domaine.etat;

import java.util.List;
import ma.enset.expedition.domaine.Expedition;
import ma.enset.expedition.domaine.Troncon;

/** Etat d'une expedition. Chaque etat decide des operations autorisees. */
public interface EtatExpedition {

    String getNom();

    void modifierItineraire(Expedition expedition, List<Troncon> itineraire);

    void expedier(Expedition expedition);

    void confirmerLivraison(Expedition expedition);
}

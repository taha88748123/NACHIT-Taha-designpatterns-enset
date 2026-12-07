package ma.enset.expedition.domaine.etat;

import java.util.List;
import ma.enset.expedition.domaine.Expedition;
import ma.enset.expedition.domaine.Troncon;
import ma.enset.expedition.domaine.TransitionInterditeException;

/** Etat initial : l'itineraire peut encore etre modifie. */
public final class EtatPreparation implements EtatExpedition {

    @Override
    public String getNom() {
        return "Preparation";
    }

    @Override
    public void modifierItineraire(Expedition expedition, List<Troncon> itineraire) {
        expedition.remplacerItineraire(itineraire);
    }

    @Override
    public void expedier(Expedition expedition) {
        expedition.verifierItineraire();
        expedition.changerEtat(new EtatEnTransit());
    }

    @Override
    public void confirmerLivraison(Expedition expedition) {
        throw new TransitionInterditeException(
                "La livraison ne peut etre confirmee que depuis l'etat En transit.");
    }
}

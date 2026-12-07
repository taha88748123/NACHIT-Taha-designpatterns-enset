package ma.enset.expedition.domaine.etat;

import java.util.List;
import ma.enset.expedition.domaine.Expedition;
import ma.enset.expedition.domaine.Troncon;
import ma.enset.expedition.domaine.TransitionInterditeException;

/** Etat terminal : aucune operation n'est autorisee. */
public final class EtatLivree implements EtatExpedition {

    @Override
    public String getNom() {
        return "Livree";
    }

    @Override
    public void modifierItineraire(Expedition expedition, List<Troncon> itineraire) {
        throw new TransitionInterditeException("Une expedition livree ne peut plus etre modifiee.");
    }

    @Override
    public void expedier(Expedition expedition) {
        throw new TransitionInterditeException("Une expedition livree ne peut plus etre expediee.");
    }

    @Override
    public void confirmerLivraison(Expedition expedition) {
        throw new TransitionInterditeException("La livraison est deja confirmee.");
    }
}

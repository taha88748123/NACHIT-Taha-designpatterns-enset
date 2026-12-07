package ma.enset.expedition.domaine.etat;

import java.util.List;
import ma.enset.expedition.domaine.Expedition;
import ma.enset.expedition.domaine.Troncon;
import ma.enset.expedition.domaine.TransitionInterditeException;

/** L'expedition est partie : seul le confirmation de livraison est possible. */
public final class EtatEnTransit implements EtatExpedition {

    @Override
    public String getNom() {
        return "En transit";
    }

    @Override
    public void modifierItineraire(Expedition expedition, List<Troncon> itineraire) {
        throw new TransitionInterditeException(
                "L'itineraire ne peut plus etre modifie lorsque l'expedition est en transit.");
    }

    @Override
    public void expedier(Expedition expedition) {
        throw new TransitionInterditeException("L'expedition est deja en transit.");
    }

    @Override
    public void confirmerLivraison(Expedition expedition) {
        expedition.changerEtat(new EtatLivree());
    }
}

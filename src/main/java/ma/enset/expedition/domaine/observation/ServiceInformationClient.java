package ma.enset.expedition.domaine.observation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import ma.enset.expedition.domaine.Expedition;

/** Exemple d'abonne : service d'information client. */
public final class ServiceInformationClient implements ObservateurExpedition {

    private final List<String> messages = new ArrayList<>();

    @Override
    public void expeditionChangee(Expedition expedition, String ancienEtat, String nouvelEtat) {
        messages.add("Information client : votre colis " + expedition.getColis().getReference()
                + " est maintenant " + nouvelEtat);
    }

    public List<String> getMessages() {
        return Collections.unmodifiableList(messages);
    }
}

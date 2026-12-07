package ma.enset.expedition.domaine.observation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import ma.enset.expedition.domaine.Expedition;

/** Exemple d'abonne : tableau de bord de supervision. */
public final class TableauDeBord implements ObservateurExpedition {

    private final List<String> messages = new ArrayList<>();

    @Override
    public void expeditionChangee(Expedition expedition, String ancienEtat, String nouvelEtat) {
        messages.add("Tableau de bord : " + expedition.getColis().getReference()
                + " " + ancienEtat + " -> " + nouvelEtat);
    }

    public List<String> getMessages() {
        return Collections.unmodifiableList(messages);
    }
}

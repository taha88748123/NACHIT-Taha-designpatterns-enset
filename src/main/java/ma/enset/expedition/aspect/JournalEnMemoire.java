package ma.enset.expedition.aspect;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Journal en memoire, suffisant pour la demonstration et les tests. */
public final class JournalEnMemoire implements Journal {

    private final List<String> entrees = new ArrayList<>();

    @Override
    public synchronized void enregistrer(String message) {
        entrees.add(message);
    }

    public synchronized List<String> getEntrees() {
        return List.copyOf(entrees);
    }

    public synchronized String getTexte() {
        return String.join(System.lineSeparator(), entrees);
    }

    public synchronized void vider() {
        entrees.clear();
    }

    public synchronized List<String> rechercher(String fragment) {
        return entrees.stream().filter(e -> e.contains(fragment)).toList();
    }

    public synchronized int taille() {
        return entrees.size();
    }
}

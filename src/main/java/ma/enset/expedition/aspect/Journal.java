package ma.enset.expedition.aspect;

/** Destination des traces de journalisation. */
public interface Journal {

    void enregistrer(String message);
}

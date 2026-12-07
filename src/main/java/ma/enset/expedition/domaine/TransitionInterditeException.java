package ma.enset.expedition.domaine;

/** Operation interdite dans l'etat courant de l'expedition. */
public class TransitionInterditeException extends IllegalStateException {

    public TransitionInterditeException(String message) {
        super(message);
    }
}

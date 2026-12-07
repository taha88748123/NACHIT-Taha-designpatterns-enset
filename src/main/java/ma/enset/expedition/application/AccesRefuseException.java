package ma.enset.expedition.application;

/** Refus d'une operation sensible faute de role suffisant. */
public class AccesRefuseException extends SecurityException {

    public AccesRefuseException(String message) {
        super(message);
    }
}

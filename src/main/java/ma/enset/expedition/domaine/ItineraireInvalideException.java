package ma.enset.expedition.domaine;

/** Itineraire vide, discontinu ou invalide. */
public class ItineraireInvalideException extends RuntimeException {

    public ItineraireInvalideException(String message) {
        super(message);
    }
}

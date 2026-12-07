package ma.enset.expedition.domaine.tarif;

import java.math.BigDecimal;

/** Composant commun du pattern Decorator : tout ce qui possede un cout. */
public interface ComposantTarifable {

    BigDecimal cout();
}

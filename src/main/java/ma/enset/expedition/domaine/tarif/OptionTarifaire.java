package ma.enset.expedition.domaine.tarif;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Decorateur abstrait : enveloppe un composant tarifable et ajoute un montant
 * fixe. Les sous-classes concretes representent les options de l'enonce.
 */
public abstract class OptionTarifaire implements ComposantTarifable {

    private final ComposantTarifable composant;
    private final OptionTroncon option;

    protected OptionTarifaire(ComposantTarifable composant, OptionTroncon option) {
        this.composant = Objects.requireNonNull(composant, "Le composant est obligatoire.");
        this.option = Objects.requireNonNull(option, "L'option est obligatoire.");
    }

    @Override
    public final BigDecimal cout() {
        return composant.cout().add(option.getMontant());
    }

    public final OptionTroncon getOption() {
        return option;
    }
}

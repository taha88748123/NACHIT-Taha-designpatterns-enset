package ma.enset.expedition.domaine.tarif;

/** Option "manutention speciale" : +7 DH. */
public final class ManutentionSpeciale extends OptionTarifaire {

    public ManutentionSpeciale(ComposantTarifable composant) {
        super(composant, OptionTroncon.MANUTENTION_SPECIALE);
    }
}

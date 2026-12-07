package ma.enset.expedition.domaine.tarif;

/** Option "suivi renforce" : +3 DH. */
public final class SuiviRenforce extends OptionTarifaire {

    public SuiviRenforce(ComposantTarifable composant) {
        super(composant, OptionTroncon.SUIVI_RENFORCE);
    }
}

package ma.enset.expedition.domaine;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;
import ma.enset.expedition.domaine.politique.PolitiqueTarifaire;
import ma.enset.expedition.domaine.tarif.ComposantTarifable;
import ma.enset.expedition.domaine.tarif.ManutentionSpeciale;
import ma.enset.expedition.domaine.tarif.OptionTroncon;
import ma.enset.expedition.domaine.tarif.SuiviRenforce;
import ma.enset.expedition.domaine.tarif.TarifDeBase;

/**
 * Portion d'itineraire entre deux sites. La politique tarifaire est
 * remplacable sans modifier cette classe (Strategy). Les options sont
 * appliquees au moment du calcul par empilement de decorateurs.
 */
public final class Troncon {

    private final Site depart;
    private final Site arrivee;
    private final BigDecimal distanceKm;
    private PolitiqueTarifaire politique;
    private final Set<OptionTroncon> options = EnumSet.noneOf(OptionTroncon.class);

    public Troncon(Site depart, Site arrivee, BigDecimal distanceKm, PolitiqueTarifaire politique) {
        if (depart == null || arrivee == null) {
            throw new IllegalArgumentException("Les sites de depart et d'arrivee sont obligatoires.");
        }
        if (depart.getCode().equals(arrivee.getCode())) {
            throw new IllegalArgumentException("Un troncon doit relier deux sites differents.");
        }
        if (distanceKm == null || distanceKm.signum() <= 0) {
            throw new IllegalArgumentException("La distance doit etre strictement positive.");
        }
        if (politique == null) {
            throw new IllegalArgumentException("La politique tarifaire est obligatoire.");
        }
        this.depart = depart;
        this.arrivee = arrivee;
        this.distanceKm = distanceKm;
        this.politique = politique;
    }

    public Site getDepart() {
        return depart;
    }

    public Site getArrivee() {
        return arrivee;
    }

    public BigDecimal getDistanceKm() {
        return distanceKm;
    }

    public PolitiqueTarifaire getPolitique() {
        return politique;
    }

    /** Remplace la strategie tarifaire sans toucher au code de Troncon. */
    public void changerPolitique(PolitiqueTarifaire nouvellePolitique) {
        this.politique = Objects.requireNonNull(nouvellePolitique, "La politique tarifaire est obligatoire.");
    }

    public void ajouterOption(OptionTroncon option) {
        options.add(Objects.requireNonNull(option, "L'option est obligatoire."));
    }

    public void retirerOption(OptionTroncon option) {
        options.remove(option);
    }

    public boolean possedeOption(OptionTroncon option) {
        return options.contains(option);
    }

    public Set<OptionTroncon> getOptions() {
        return Collections.unmodifiableSet(options);
    }

    /**
     * Cout du troncon pour un poids donne : tarif de base puis chaque option.
     * BigDecimal est utilise jusqu'au resultat final, arrondi au centime.
     */
    public BigDecimal cout(BigDecimal poidsKg) {
        if (poidsKg == null || poidsKg.signum() <= 0) {
            throw new IllegalArgumentException("Le poids doit etre strictement positif.");
        }

        ComposantTarifable composant = new TarifDeBase(politique, poidsKg, distanceKm);
        for (OptionTroncon option : options) {
            composant = switch (option) {
                case SUIVI_RENFORCE -> new SuiviRenforce(composant);
                case MANUTENTION_SPECIALE -> new ManutentionSpeciale(composant);
            };
        }
        return composant.cout().setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String toString() {
        return depart.getCode() + " -> " + arrivee.getCode() + " (" + distanceKm + " km)";
    }
}

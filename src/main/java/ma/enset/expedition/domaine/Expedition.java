package ma.enset.expedition.domaine;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import ma.enset.expedition.domaine.etat.EtatExpedition;
import ma.enset.expedition.domaine.etat.EtatPreparation;
import ma.enset.expedition.domaine.observation.ObservateurExpedition;

/**
 * Expedition d'un colis sur un itineraire ordonne.
 *
 * Les methodes remplacerItineraire, verifierItineraire et changerEtat sont
 * publiques pour permettre aux classes du pattern State, placees dans un
 * sous-package, de cooperer avec le contexte. Le point d'entree applicatif
 * reste ServiceExpedition.
 */
public final class Expedition {

    private final Colis colis;
    private final List<Troncon> itineraire = new ArrayList<>();
    private final List<ObservateurExpedition> observateurs = new ArrayList<>();
    private EtatExpedition etat = new EtatPreparation();

    public Expedition(Colis colis) {
        this.colis = Objects.requireNonNull(colis, "Le colis est obligatoire.");
    }

    public Colis getColis() {
        return colis;
    }

    public String getEtat() {
        return etat.getNom();
    }

    public EtatExpedition getEtatCourant() {
        return etat;
    }

    public List<Troncon> getItineraire() {
        return List.copyOf(itineraire);
    }

    /** Delègue la modification a l'etat courant (pattern State). */
    public void modifierItineraire(List<Troncon> nouveauItineraire) {
        if (nouveauItineraire == null) {
            throw new IllegalArgumentException("L'itineraire ne peut pas etre null.");
        }
        etat.modifierItineraire(this, List.copyOf(nouveauItineraire));
    }

    /** Ajoute un troncon en conservant l'ancien itineraire si le nouveau est invalide. */
    public void ajouterTroncon(Troncon troncon) {
        if (troncon == null) {
            throw new IllegalArgumentException("Le troncon est obligatoire.");
        }
        List<Troncon> copie = new ArrayList<>(itineraire);
        copie.add(troncon);
        modifierItineraire(copie);
    }

    public void expedier() {
        etat.expedier(this);
    }

    public void confirmerLivraison() {
        etat.confirmerLivraison(this);
    }

    /**
     * Verifie que l'itineraire contient au moins un troncon et que l'arrivee
     * de chaque troncon correspond au depart du suivant.
     */
    public void verifierItineraire() {
        if (itineraire.isEmpty()) {
            throw new ItineraireInvalideException("L'itineraire doit contenir au moins un troncon.");
        }
        for (int i = 1; i < itineraire.size(); i++) {
            String arriveePrecedente = itineraire.get(i - 1).getArrivee().getCode();
            String departCourant = itineraire.get(i).getDepart().getCode();
            if (!arriveePrecedente.equals(departCourant)) {
                throw new ItineraireInvalideException(
                        "Itineraire discontinu : le troncon " + i
                                + " part de " + departCourant
                                + " alors que le precedent arrive a " + arriveePrecedente + ".");
            }
        }
    }

    /** Valide puis remplace l'itineraire. Utilise par le pattern State. */
    public void remplacerItineraire(List<Troncon> nouveauItineraire) {
        List<Troncon> copie = List.copyOf(nouveauItineraire);
        if (copie.isEmpty()) {
            throw new ItineraireInvalideException("L'itineraire doit contenir au moins un troncon.");
        }
        for (int i = 1; i < copie.size(); i++) {
            String arriveePrecedente = copie.get(i - 1).getArrivee().getCode();
            String departCourant = copie.get(i).getDepart().getCode();
            if (!arriveePrecedente.equals(departCourant)) {
                throw new ItineraireInvalideException(
                        "Itineraire discontinu : le troncon " + i
                                + " part de " + departCourant
                                + " alors que le precedent arrive a " + arriveePrecedente + ".");
            }
        }
        itineraire.clear();
        itineraire.addAll(copie);
    }

    /**
     * Applique une transition et notifie les abonnes uniquement si l'etat
     * change reellement.
     */
    public void changerEtat(EtatExpedition nouvelEtat) {
        Objects.requireNonNull(nouvelEtat, "Le nouvel etat est obligatoire.");
        String ancien = etat.getNom();
        String nouveau = nouvelEtat.getNom();
        if (ancien.equals(nouveau)) {
            return;
        }
        etat = nouvelEtat;
        for (ObservateurExpedition observateur : List.copyOf(observateurs)) {
            observateur.expeditionChangee(this, ancien, nouveau);
        }
    }

    public void abonner(ObservateurExpedition observateur) {
        Objects.requireNonNull(observateur, "L'observateur est obligatoire.");
        if (!observateurs.contains(observateur)) {
            observateurs.add(observateur);
        }
    }

    public void desabonner(ObservateurExpedition observateur) {
        observateurs.remove(observateur);
    }

    public int nombreAbonnes() {
        return observateurs.size();
    }

    /** Estimation disponible seulement si l'itineraire est valide. */
    public BigDecimal estimerCout() {
        verifierItineraire();
        BigDecimal total = BigDecimal.ZERO;
        for (Troncon troncon : itineraire) {
            total = total.add(troncon.cout(colis.getPoidsKg()));
        }
        return total.setScale(2, RoundingMode.HALF_UP);
    }
}

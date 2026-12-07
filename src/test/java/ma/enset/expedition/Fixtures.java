package ma.enset.expedition;

import java.math.BigDecimal;
import ma.enset.expedition.domaine.Colis;
import ma.enset.expedition.domaine.Expedition;
import ma.enset.expedition.domaine.Site;
import ma.enset.expedition.domaine.Troncon;
import ma.enset.expedition.domaine.TypeSite;
import ma.enset.expedition.domaine.politique.PolitiqueTarifaire;
import ma.enset.expedition.domaine.politique.TarifStandard;

/** Petites fabriques partagees par les tests. */
public final class Fixtures {

    private Fixtures() {
    }

    public static BigDecimal bd(String valeur) {
        return new BigDecimal(valeur);
    }

    public static Site depot() {
        return new Site("DEP-MOH", "Depot Mohammedia", TypeSite.DEPOT);
    }

    public static Site tri() {
        return new Site("TRI-CAS", "Centre de tri Casablanca", TypeSite.CENTRE_TRI);
    }

    public static Site relais() {
        return new Site("REL-RAB", "Point relais Rabat", TypeSite.POINT_RELAIS);
    }

    public static Colis colis() {
        return new Colis("COL-001", bd("2"));
    }

    public static Troncon troncon(Site depart, Site arrivee, String distance) {
        return new Troncon(depart, arrivee, bd(distance), new TarifStandard());
    }

    public static Troncon troncon(Site depart, Site arrivee, String distance,
                                  PolitiqueTarifaire politique) {
        return new Troncon(depart, arrivee, bd(distance), politique);
    }

    /** Expedition avec l'itineraire continu DEP-MOH -> TRI-CAS -> REL-RAB. */
    public static Expedition expeditionValide() {
        Expedition expedition = new Expedition(colis());
        expedition.ajouterTroncon(troncon(depot(), tri(), "10"));
        expedition.ajouterTroncon(troncon(tri(), relais(), "25"));
        return expedition;
    }
}

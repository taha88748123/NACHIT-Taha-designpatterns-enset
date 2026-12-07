package ma.enset.expedition.application;

import ma.enset.expedition.aspect.AspectJournalisation;
import ma.enset.expedition.aspect.AspectSecurite;
import ma.enset.expedition.aspect.Journal;
import ma.enset.expedition.aspect.JournalEnMemoire;

/**
 * Fabrique du service applicatif. Le chainage est :
 * journalisation -> securite -> implementation metier.
 *
 * La journalisation est la plus externe pour pouvoir tracer egalement les
 * refus produits par l'aspect de securite.
 */
public final class ApplicationExpedition {

    private ApplicationExpedition() {
    }

    public static ServiceExpedition creerService(Journal journal) {
        ServiceExpedition metier = new ServiceExpeditionImpl();
        ServiceExpedition securise = AspectSecurite.creer(metier, ServiceExpedition.class);
        return AspectJournalisation.creer(securise, ServiceExpedition.class, journal);
    }

    public static ServiceExpedition creerService() {
        return creerService(new JournalEnMemoire());
    }
}

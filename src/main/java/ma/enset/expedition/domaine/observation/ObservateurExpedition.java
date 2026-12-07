package ma.enset.expedition.domaine.observation;

import ma.enset.expedition.domaine.Expedition;

/** Abonne notifie apres un changement d'etat reussi (pattern Observer). */
public interface ObservateurExpedition {

    void expeditionChangee(Expedition expedition, String ancienEtat, String nouvelEtat);
}

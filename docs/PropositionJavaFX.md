# Proposition d'interface JavaFX

Cette proposition n'a pas ete executee dans l'environnement de l'examen. La
maquette correspondante est `docs/images/maquette-javafx.png` (source HTML :
`docs/maquette-javafx.html`). Elle est presentee comme une maquette, pas comme
une capture d'application reelle.

## Ecran principal

| Zone | Contenu | Liaison avec le modele |
|---|---|---|
| Colis | reference, poids en kg | `ServiceExpedition.creerColis` |
| Nouveau troncon | site de depart, site d'arrivee, distance | `creerTroncon` |
| Tarif | boutons radio Standard / Express | `TarifStandard`, `TarifExpress` |
| Options | cases Suivi renforce (+3 DH), Manutention speciale (+7 DH) | `Troncon.ajouterOption` |
| Itineraire | `TableView` des troncons | `Expedition.getItineraire()` |
| Cout | label calcule | `ServiceExpedition.estimerCout` |
| Etat | badge Preparation / En transit / Livree | `ServiceExpedition.etat` |
| Actions | Expédier, Confirmer la livraison | `expedier(agent, expedition)` |
| Notifications | liste des messages | `TableauDeBord` et `ServiceInformationClient` |

## Principe de branchement

Le controleur JavaFX ne doit contenir aucune formule de prix ni aucune regle de
transition. Il appelle uniquement l'interface `ServiceExpedition` :

```java
public final class ExpeditionControleur {
    private final ServiceExpedition service;
    private final Utilisateur utilisateur;

    public BigDecimal estimer(Expedition expedition) {
        return service.estimerCout(expedition);
    }

    public void expedier(Expedition expedition) {
        service.expedier(utilisateur, expedition);
        etatLabel.setText(service.etat(expedition));
    }
}
```

Les boutons sensibles passent ainsi par `AspectSecurite` ; un utilisateur CLIENT
recoit `AccesRefuseException` et l'etat n'est pas modifie. Les notifications
peuvent etre affichees dans une `ListView` en abonnant un observateur a
l'expedition.

## Limite

Le prototype JavaFX n'est pas compile ni lance dans ce depot. La proposition
reste volontairement limitee a la maquette et au branchement decrit ci-dessus,
conformement a la consigne qui interdit de pretendre qu'une interface a ete
executee si ce n'est pas le cas.

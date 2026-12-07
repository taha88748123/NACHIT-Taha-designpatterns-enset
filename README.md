# Examen Design Patterns - Systeme de suivi d'expeditions

Projet Java 17 (Maven) realise dans le cadre de l'examen de Design Patterns
(FI GLSID, ENSET Mohammedia, 2026).

## Objectif

Modeliser un colis, des sites, un itineraire de troncons et une expedition, puis :

- calculer le cout d'un troncon avec une politique tarifaire interchangeable
  (Strategy) ;
- reutiliser un ancien calculateur exprime en grammes et en centimes (Adapter) ;
- ajouter des options cumulables au cout d'un troncon (Decorator) ;
- gerer le cycle Preparation -> En transit -> Livree avec des etats explicites
  (State) ;
- notifier les abonnes uniquement apres une transition reussie (Observer) ;
- journaliser les appels au service applicatif et controler le role AGENT
  (aspects implementes par proxy dynamique Java).

## Prerequis

- JDK 17
- Maven 3.9 ou plus recent

## Compilation et execution

```bash
mvn clean test
mvn compile exec:java
```

La classe de demonstration est `ma.enset.expedition.demo.Main`. Elle affiche
les couts, les transitions, les notifications, un refus d'acces et le journal.

## Rapport

Le rapport LaTeX est dans `rapport/rapport.tex` et le PDF compile dans
`rapport/rapport.pdf` (9 pages, page de garde comprise). Les diagrammes Mermaid
sont dans `docs/diagrammes/` et les captures dans `docs/images/`.

## Tests

```bash
mvn test
```

Les tests JUnit 5 couvrent les validations, les tarifs Standard/Express,
l'adaptateur, les decorateurs, les etats, les observateurs et la securite.

## Organisation

- `domaine` : entites, validations, strategies, adaptateur, decorateurs, etats
  et observateurs ;
- `application` : service applicatif et utilisateur ;
- `aspect` : journalisation et controle d'acces par proxy dynamique ;
- `demo` : scenario executable ;
- `docs` : diagrammes Mermaid, maquette JavaFX et journaux d'execution ;
- `rapport` : source LaTeX et PDF du rapport.

## Limites assumees

Le controle transversal est realise avec `java.lang.reflect.Proxy` (comme le
fait Spring AOP pour ses proxys), et non avec AspectJ. Cette solution ne
necessite aucune dependance supplementaire ; elle est presentee comme un
mecanisme d'interception et non comme du tissage AspectJ.

La maquette JavaFX est une proposition visuelle documentee ; elle n'a pas ete
executee dans cet environnement. Le modele metier reste utilisable depuis une
future interface JavaFX via l'interface `ServiceExpedition`.

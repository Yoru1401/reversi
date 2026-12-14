# Reversi — application web

Jeu de Reversi (Othello) à deux joueurs dans le navigateur.

Règle métier : un coup est légal s'il encadre au moins un pion adverse en ligne droite
(8 directions) ; les pions encadrés sont retournés. Un joueur sans coup légal passe son tour ;
la partie se termine quand aucun des deux ne peut jouer ; celui qui a le plus de pions gagne.

## Prérequis
- Java 17 (JDK)
- Rien d'autre : Maven est fourni par le wrapper `./mvnw`

## Démarrage
    ./mvnw spring-boot:run
puis ouvrir http://localhost:8080 et cliquer sur une case pour jouer.

## Construire et lancer les tests (une seule commande)
    ./mvnw verify
Résultat attendu : `BUILD SUCCESS`, 17 tests, 0 échec.

## Organisation du code
- `fr.uphf.reversi.domaine` : règles du jeu et ports (aucune dépendance à Spring)
- `fr.uphf.reversi.web` : contrôleur HTTP (adapter d'entrée) et notification affichée dans la page
- `fr.uphf.reversi.stockage` : partie gardée en mémoire (adapter du port `PartieRepository`)

## Documentation
- Fiche de cadrage : `docs/fiche-de-cadrage.md`
- Décisions d'architecture : `docs/adr/`
- Captures (mesures, recherche d'imports) : `docs/captures/`
- Journaux de prompts : `docs/journal-prompts-*.md`
- Bilans individuels : `docs/bilan-*.md`

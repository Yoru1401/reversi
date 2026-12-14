# ADR 0002 — Monolithe modulaire en architecture hexagonale

Statut : accepté

## Contexte
- Petite application, deux développeurs, une seule application à déployer.
- Le sujet demande que les règles du jeu ne dépendent d'aucune technologie,
  et que les données soient gardées en mémoire derrière un port.

## Options envisagées
1. Microservices (par exemple un service « règles » et un service « web »).
2. Monolithe en couches classique, où le métier appelle directement le stockage.
3. Monolithe modulaire en architecture hexagonale (ports et adapters).

## Décision
Option 3 : une seule application Spring Boot, découpée en trois packages.
- `domaine` : règles (`Regles`, `Partie`, `Plateau`) et ports (`NotificationPort`, `PartieRepository`).
  Il n'importe ni Spring, ni `web`, ni `stockage`.
- `web` : `ReversiController` (adapter d'entrée) et `NotificationPage` (adapter de `NotificationPort`).
- `stockage` : `PartieEnMemoire` (adapter de `PartieRepository`).

Tous les imports pointent vers le domaine. Spring crée les adapters (`@Component`, `@Controller`)
et les passe par les constructeurs.

Option 1 rejetée : des appels réseau entre services, et plus de déploiements, pour un jeu qui tient en mémoire.
Option 2 rejetée : le métier dépendrait du stockage, et on ne pourrait plus le tester sans lui.

## Vérification
    grep -rE "import (org\.springframework|fr\.uphf\.reversi\.(web|stockage))" src/main/java/fr/uphf/reversi/domaine
La commande n'affiche rien (capture `docs/captures/grep-domaine.png`).

## Conséquences
- (+) Le domaine se teste sans Spring : ReglesTest, PartieTest, PlateauTest, avec `NotificationEspion` à la place de la page.
- (+) On peut remplacer `PartieEnMemoire` (par exemple par un fichier) sans toucher au domaine ni au contrôleur.
- (−) Le compilateur n'impose pas la règle des imports : seule la commande grep la vérifie.
- (−) Spring crée un seul contrôleur et un seul `PartieEnMemoire` : tous les navigateurs partagent la même partie.

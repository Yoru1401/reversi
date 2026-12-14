# Fiche de cadrage — Reversi web

Équipe : Colin Florian, Talma Théo
Thème : jeu de Reversi (Othello) à deux joueurs dans le navigateur.
Stack : Java 17, Spring Boot, Maven, Thymeleaf, JUnit 5.
Règle métier : un coup est légal s'il encadre au moins un pion adverse en ligne droite (8 directions) ;
les pions encadrés sont retournés ; un joueur sans coup passe ; la partie finit quand personne ne peut jouer.

## 1. Tableau de conformité

| Notion du cours | Ce qu'on attend dans votre projet | En pratique |
|---|---|---|
| Construction et outillage | Outil standard, dépendances déclarées, une commande unique pour construire et tester | `pom.xml` (Maven, wrapper `./mvnw`) ; commande unique `./mvnw verify` → BUILD SUCCESS, 17 tests, 0 échec (capture `docs/captures/mvnw-verify.png`) |
| Architecture (hexagonale) | Domaine isolé par des ports ; un port avec deux adapters ; données en mémoire derrière un port ; web = adapter d'entrée | Schéma §2 ; recherche d'imports §3 (capture `docs/captures/grep-domaine.png`) ; port `NotificationPort` + adapters `NotificationPage` (web) et `NotificationEspion` (tests) ; port `PartieRepository` + adapter `PartieEnMemoire` (commit `d93ed3d`) ; adapter d'entrée `ReversiController` |
| Style d'architecture | Choix justifié monolithe modulaire / service | Décision `docs/adr/0002-monolithe-modulaire.md` ; résumé §4 |
| Principes SOLID | Lesquels, où, pourquoi | Tableau §5 |
| Design patterns | Problème, pattern, classes ; aucun pattern « pour faire joli » | Tableau §6 |
| Tests et TDD | Test d'abord sur au moins deux fonctionnalités ; au moins un test d'intégration | §7 : paires de commits `rouge:` / `vert:` sur `Regles` et `Partie` ; 2 tests d'intégration ; rapport `./mvnw verify` (capture `mvnw-verify.png`) |
| Refactoring | Au moins deux refactorings ; un avant/après commenté | §8 : 3 refactorings (`a072211`, `6fcf579`, `f745a97`), avant/après commenté du 3e |
| Écoconception | Deux mesures chiffrées avant/après une optimisation | §9 : lectures du plateau 20578 → 8712 (−57,7 %) ; requêtes serveur par clic 3 → 1 (−67 %) |
| Asynchrone | Traitement asynchrone ou justification écrite de son absence | Décision `docs/adr/0001-pas-de-traitement-asynchrone.md` |
| Web | Interface utilisable | Capture `docs/captures/interface.png` ; liste de contrôle §10 ; analyse de prompts §11 |

## 2. Schéma
```mermaid
graph LR
  subgraph web
    RC[ReversiController]
    NP[NotificationPage]
  end
  subgraph domaine
    P[Partie]
    R[Regles]
    PL[Plateau]
    NPort[[NotificationPort]]
    PRepo[[PartieRepository]]
  end
  subgraph stockage
    PEM[PartieEnMemoire]
  end
  RC --> P
  RC --> PRepo
  P --> R
  P --> PL
  P --> NPort
  NP -. implémente .-> NPort
  PEM -. implémente .-> PRepo
```
Flèche pleine = « utilise », pointillés = « implémente ». Aucune flèche ne part du domaine vers `web` ou `stockage` :
tous les imports pointent vers le domaine. Spring crée les adapters (`@Component`, `@Controller`) et les passe par les constructeurs.

## 3. Recherche d'imports (domaine isolé)
    grep -rE "import (org\.springframework|fr\.uphf\.reversi\.(web|stockage))" src/main/java/fr/uphf/reversi/domaine
Aucune ligne affichée : le domaine n'importe ni Spring, ni `web`, ni `stockage` (capture `docs/captures/grep-domaine.png`).

## 4. Style d'architecture
Monolithe modulaire : un seul déploiement Spring Boot, trois packages (`domaine`, `web`, `stockage`).
Aucun besoin réel ne justifie un service séparé : tout tient en mémoire, deux joueurs sur un même navigateur,
un service « règles » séparé ajouterait des appels réseau et un second déploiement sans rien apporter.
Couches classiques rejetées : le métier dépendrait du stockage et ne se testerait plus seul. Détail : ADR 0002.

## 5. Principes SOLID

| Principe | Classes concernées | Pourquoi / preuve |
|---|---|---|
| S — responsabilité unique | `Regles` (calcul des retournements), `Plateau` (cases), `Partie` (tours, fin de partie) | chaque classe a une seule raison de changer ; trois fichiers de test distincts |
| O — ouvert / fermé | `PartieRepository`, `PartieEnMemoire` | ajouter un stockage = une nouvelle classe ; `git show d93ed3d --stat` : aucune ligne de `Partie`, `Regles`, `Plateau` modifiée |
| L — substitution de Liskov | `PlateauCompteur` remplace `Plateau` ; `NotificationEspion` remplace `NotificationPage` | `MesureEcoconceptionTest` et `PartieTest` passent sans modifier `Partie` |
| I — ségrégation des interfaces | `NotificationPort` : une seule méthode `partieTerminee(int, int)` | `message()` et `effacer()`, utiles seulement au web, restent dans `NotificationPage` |
| D — inversion des dépendances | `Partie` → `NotificationPort` ; `ReversiController` → `PartieRepository` | le haut niveau dépend d'interfaces du domaine, jamais des adapters (recherche §3) |

## 6. Design patterns

| Problème rencontré | Pattern | Classes |
|---|---|---|
| Le domaine doit annoncer la fin de partie sans connaître la page web | Adapter (port / adapter) | `NotificationPort` ; `NotificationPage`, `NotificationEspion` |
| Ranger la partie quelque part sans que le contrôleur sache où | Repository | `PartieRepository` ; `PartieEnMemoire` |
| Tester `Partie` sans démarrer Spring et vérifier la notification envoyée | Doublure de test (espion) | `NotificationEspion` |
| `Partie` ne doit pas créer elle-même ses adapters | Injection de dépendances par constructeur | `Partie`, `ReversiController` (objets fournis par Spring) |

Pas de Strategy : il n'existe qu'une seule règle de jeu, une interface de plus serait « pour faire joli ».

## 7. Tests et TDD

Deux fonctionnalités écrites test d'abord : un commit `rouge:` (test qui échoue) puis un commit `vert:` (code minimal).

| Fonctionnalité | Test | Rouge | Vert |
|---|---|---|---|
| Retournements (`Regles`) | suiteNonFermeeNeRetourneRien | `9b66284` | `4dd8d7f` |
| | coupVersLEstRetourne (8 directions) | `f7526d1` | `f846727` |
| | coupSurCaseOccupeeNeRetourneRien | `a40a646` | `34b2426` |
| | coupHorsPlateauNeRetourneRien | `2ff1cf5` | `49f9464` |
| Déroulement de partie (`Partie`) | premierCoupEstAppliqueEtDonneLeTraitABlanc | `aa49e78` | `0528408` |
| | coupIllegalEstRefuse | `cf41f73` | `f18ea66` |
| | joueurSansCoupPasseSonTour | `0a114c1` | `20f920e` |
| | finDePartieNotifieLeScoreUneSeuleFois | `e4e8945` | `c3fa655` |

Démonstration d'un cycle : `git switch --detach f7526d1` puis `./mvnw test` (échec), `git switch --detach f846727` puis `./mvnw test` (succès), enfin `git switch main`.
Honnêteté : le tout premier test (`premierCoupNoirRetourneUnPion`, `366dc88`) a été commité directement au vert.

Tests d'intégration :
- `NotificationPageIntegrationTest` : les tests de `Partie` utilisent l'espion, donc un bug dans `NotificationPage`
  leur échappe. En inversant les conditions de victoire dans `NotificationPage`, ce test passe au rouge
  alors que les 13 tests unitaires restent verts.
- `ReversiControllerIntegrationTest` (MockMvc) : joue (2,3) par HTTP, vérifie le statut 200, le score
  et la case elle-même (`cases[2][3] == "NOIR"`, `cases[3][2] == "VIDE"`). Le score seul ne suffit pas :
  le plateau de départ est symétrique, une inversion ligne/colonne donnerait le même score (commit `a53fed5`).

Rapport : `./mvnw verify` → 17 tests, 0 échec (capture `docs/captures/mvnw-verify.png`, rapports dans `target/surefire-reports/`).

## 8. Refactorings (comportement inchangé, tests verts avant et après)

| # | Commit | Changement | Pourquoi |
|---|---|---|---|
| 1 | `a072211` | extraction de `retournesDansDirection` dans `Regles` | une méthode pour une direction, appelée pour chacune ; a permis de passer à 8 directions sans dupliquer |
| 2 | `6fcf579` | `NotificationPort` reçu par le constructeur de `Partie` | `Partie` ne crée plus son adapter ; testable avec l'espion |
| 3 | `f745a97` | fin de `jouer` : réutilise `aUnCoup(adverse)` au lieu de rappeler `estTerminee()` | supprime un parcours du plateau par coup (§9) |

Avant/après commenté du refactoring 3 (`git show f745a97`) :

```java
// AVANT : après chaque coup, estTerminee() relance aUnCoup(NOIR) (et parfois aUnCoup(BLANC)),
// alors qu'on vient déjà de calculer si l'adversaire peut jouer.
if (aUnCoup(joueurCourant.adverse())) {
    joueurCourant = joueurCourant.adverse();
}
if (estTerminee()) {
    notifications.partieTerminee(plateau.compter(Couleur.NOIR), plateau.compter(Couleur.BLANC));
}
return true;
```
```java
// APRÈS : si l'adversaire peut jouer, la partie n'est pas finie, rien d'autre à vérifier.
// Le second parcours n'a lieu que si l'adversaire passe.
Couleur adverse = joueurCourant.adverse();
if (aUnCoup(adverse)) {
    joueurCourant = adverse;
} else if (!aUnCoup(joueurCourant)) {
    notifications.partieTerminee(plateau.compter(Couleur.NOIR), plateau.compter(Couleur.BLANC));
}
return true;
```
Appels à `aUnCoup` : coup ordinaire 2 → 1, passe 2 → 2, fin de partie 3 → 2.
Comportement inchangé : `joueurSansCoupPasseSonTour` et `finDePartieNotifieLeScoreUneSeuleFois` restent verts.

## 9. Écoconception

Mesures reproductibles : même scénario, même chiffre à chaque exécution.

| Indicateur | Méthode | Avant | Après | Gain |
|---|---|---|---|---|
| Lectures du plateau (`get`) sur une partie complète de 60 coups | `MesureEcoconceptionTest` : sous-classe `PlateauCompteur` qui compte les appels à `get` ; partie fixe (toujours le premier coup légal) ; compteur actif seulement pendant `jouer` | 20578 | 8712 | −57,7 % |
| Requêtes HTTP vers le serveur par clic | Onglet Réseau de Firefox, journal vidé, un clic sur une case légale (captures `reseau-avant.png`, `reseau-apres-redirection.png`, `reseau-apres.png`) ; le 200 sur `/jouer` est vérifié par `ReversiControllerIntegrationTest` | 3 (302 + 200 + favicon 404) | 1 | −67 % |

- Mesure 1 : commit de mesure `b1c0382` (avant), optimisation `f745a97` (après).
- Mesure 2, en deux étapes : `/jouer` renvoie la page au lieu de rediriger (`9b0e23b`, 3 → 2),
  puis icône intégrée `<link rel="icon" href="data:,">` (`bfd084e`, 2 → 1). La ligne `data:,` encore affichée
  par Firefox a 0 B transféré et aucun domaine : ce n'est pas une requête au serveur.
- Octets transférés par clic : 21,06 kB → 8,77 kB, avec réserve (Firefox avait mis le 404 en cache sur la capture intermédiaire).
- Choix sobres : aucune dépendance au-delà de Spring Web et Thymeleaf ; pas de JavaScript ; pas de cache (non justifié) ;
  pas de polling (ADR 0001).
- Limite : ce sont des indicateurs indirects (lectures, requêtes), pas des joules ; ils comparent avant/après sur un même scénario.

## 10. Liste de contrôle web

| Point | État | Preuve |
|---|---|---|
| On peut jouer une partie complète en cliquant | fait | capture `interface.png` ; tour et score affichés en haut de la page |
| Fin de partie annoncée avec le vainqueur | fait | message de `NotificationPage` ; `NotificationPageIntegrationTest` |
| Nouvelle partie | fait | lien « Nouvelle partie » (`/nouvelle`) |
| Page sans JavaScript ni ressource externe | fait | `plateau.html` : HTML + CSS intégré, aucune balise `<script>` |
| 1 requête serveur par action | fait | §9, captures réseau |
| Coup illégal refusé par le serveur | fait | `partie.jouer` renvoie `false` ; test `coupIllegalEstRefuse` |
| Paramètre hors plateau | fait | `curl -s -o /dev/null -w "%{http_code}\n" "http://localhost:8080/jouer?l=99&c=0"` → 200, plateau inchangé |
| Paramètre non numérique | fait | `curl -s -o /dev/null -w "%{http_code}\n" "http://localhost:8080/jouer?l=abc&c=0"` → 400 |
| Rechargement après un coup | assumé | le navigateur renvoie `/jouer` ; case occupée, coup refusé, rien ne change |
| `/jouer` modifie l'état en GET | limite connue | choisi pour garder de simples liens sans formulaire ni JavaScript |
| Plusieurs navigateurs | limite connue | un seul `PartieEnMemoire` : tous partagent la même partie (ADR 0002) |

## 11. Analyse de trois prompts

| Catégorie | Prompt (résumé) | Ce que l'IA a produit | Ce qu'on a vérifié / corrigé |
|---|---|---|---|
| A bien fonctionné | « Réduire le calcul fait à chaque coup dans `Partie.jouer` » | réutiliser le résultat de `aUnCoup(adverse)` au lieu de rappeler `estTerminee()` | vérifié par un compteur reproductible (20578 → 8712) et par les tests de passe et de fin de partie, toujours verts (`f745a97`) |
| Code faux | « Écrire le test d'intégration du contrôleur » | un test MockMvc qui ne vérifiait que le score après le coup (2,3) | ce test restait vert avec ligne et colonne inversées (plateau de départ symétrique) ; ajout de la vérification des cases jouée et symétrique (`a53fed5`) |
| Peu sobre | « Mesurer le gain de la suppression de la redirection » | une estimation de 2 requêtes avant, 1 après | la capture en montrait 3 : le navigateur demandait `favicon.ico` (404) à chaque page ; ajout d'une icône intégrée (`bfd084e`), 3 → 1 mesuré |

Ce qu'on a corrigé, en résumé : un test vert ne prouve que ce qu'il vérifie, et une estimation d'IA se confirme par une mesure.

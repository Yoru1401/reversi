# Journal de prompts

Outil : assistant IA conversationnel (Claude), utilisé comme tuteur et pour générer du code.
Règle suivie : tout code proposé est relu, testé (`./mvnw test`) et commité seulement si les tests passent.

| Date | Prompt (résumé) | Ce que l'IA a produit | Vérification / correction | Commit |
|---|---|---|---|---|
| 2026-12-03 | Expliquer la règle de légalité d'un coup de Reversi | explication par encadrement en ligne droite, 8 directions | vérifié sur des positions du plateau de départ | — |
| 2026-12-03 | Guider le premier cycle TDD sur `Regles` | proposition de tests rouges (suite non fermée, case occupée, hors plateau) | tests écrits par nous, rouge puis vert à chaque fois | `9b66284` … `49f9464` |
| 2026-12-03 | Comment éviter de dupliquer le parcours pour 8 directions | extraction d'une méthode `retournesDansDirection` | tests verts avant et après | `a072211`, `f846727` |
| 2026-12-07 | Guider le TDD de `Partie` (tour, coup illégal, passe, fin) | liste de tests à écrire dans l'ordre | chaque test vu rouge avant le code | `aa49e78` … `d80eba6` |
| 2026-12-14 | Comment `Partie` peut annoncer la fin sans connaître le web | port `NotificationPort` injecté par le constructeur, espion pour les tests | `finDePartieNotifieLeScoreUneSeuleFois` rouge puis vert | `6fcf579`, `c3fa655` |
| 2026-12-14 | Écrire l'adapter web, le contrôleur et la vue Thymeleaf | `NotificationPage`, `ReversiController`, `plateau.html` | partie jouée dans le navigateur | `c547cc3` |
| 2026-12-14 | Écrire les tests d'intégration (Spring Boot 4) | `NotificationPageIntegrationTest`, test MockMvc du contrôleur | le test du contrôleur ne vérifiait que le score : resté vert avec ligne/colonne inversées (plateau symétrique) ; ajout de la vérification des cases | `7ebb2d1`, `a53fed5` |
| 2026-12-14 | Proposer une mesure d'écoconception reproductible | compteur de lectures `PlateauCompteur` + partie fixe | même chiffre à chaque exécution : 20578 lectures | `b1c0382` |
| 2026-12-14 | Réduire le calcul fait à chaque coup | réutiliser `aUnCoup(adverse)` au lieu de rappeler `estTerminee()` | tests de passe et de fin verts ; 20578 → 8712 lectures | `f745a97` |
| 2026-12-14 | Supprimer la redirection après un coup | `/jouer` renvoie la page directement | l'IA annonçait 2 → 1 requêtes ; la capture en montrait 3 (favicon 404) ; ajout d'une icône intégrée, 3 → 1 mesuré | `9b0e23b`, `bfd084e` |
| 2026-12-14 | Garder la partie en mémoire derrière un port | `PartieRepository` + adapter `PartieEnMemoire` | 17 tests verts ; grep du domaine vide | `d93ed3d` |
| 2026-12-14 | Rédiger README, ADR et fiche de cadrage | documents pré-remplis | première fiche non conforme au tableau du sujet (lignes et colonnes différentes, ligne « Construction » absente) : refaite d'après le sujet p. 2–3 ; liens et captures vérifiés | `66d4a80`, `dfa9800` |

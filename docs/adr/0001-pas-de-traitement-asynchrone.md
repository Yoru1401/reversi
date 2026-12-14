# ADR 0001 — Pas de traitement asynchrone

Statut : accepté

## Contexte
- Un coup de Reversi est un calcul court en mémoire : sur une partie complète de 60 coups,
  `jouer` lit le plateau 8712 fois au total (MesureEcoconceptionTest), soit environ 145 lectures par coup.
- Aucun appel lent n'est fait pendant un coup : pas de base de données, pas de fichier, pas de service distant.
- Les deux joueurs jouent sur le même navigateur, chacun son tour : aucun autre client n'a besoin d'être prévenu.

## Options envisagées
1. Traitement synchrone dans la requête HTTP.
2. Traitement asynchrone (`@Async`, file de messages) avec mise à jour de la page par WebSocket ou par interrogation régulière (polling).

## Décision
Option 1 : chaque clic envoie une requête `/jouer`, le coup est calculé dans cette requête,
et la réponse contient directement la page à jour.

## Conséquences
- (+) Simple à lire et à tester : ReversiControllerIntegrationTest vérifie le coup et la page en une seule requête.
- (+) Écoconception : aucune requête en tâche de fond. Le polling, cité en exemple de gaspillage dans le cours
  d'écoconception (p. 10), interrogerait le serveur même quand personne ne joue.
- (−) Si deux navigateurs ouvrent l'application, l'un ne voit le coup de l'autre qu'en rechargeant la page.
- À revoir si on ajoute le jeu à distance entre deux machines : il faudrait alors pousser les coups (WebSocket ou SSE).

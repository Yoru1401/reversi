package fr.uphf.reversi.domaine;

import java.util.List;

public class Partie {
    private final Plateau plateau;
    private final Regles regles = new Regles();
    private final NotificationPort notifications;
    private Couleur joueurCourant = Couleur.NOIR;

    public Partie(NotificationPort notifications) {
        this(Plateau.initial(), notifications);
    }

    public Partie(Plateau plateau, NotificationPort notifications) {
        this.plateau = plateau;
        this.notifications = notifications;
    }

    public Plateau plateau() {
        return plateau;
    }

    public Couleur joueurCourant() {
        return joueurCourant;
    }

    private boolean aUnCoup(Couleur c) {
        for (int l = 0; l < Plateau.TAILLE; l++) {
            for (int col = 0; col < Plateau.TAILLE; col++) {
                if (!regles.pionsRetournes(plateau, new Position(l, col), c).isEmpty()) {
                    return true;
                }
            }
        }
        return false;
    }

    public boolean jouer(Position pos) {
        List<Position> retournes = regles.pionsRetournes(plateau, pos, joueurCourant);
        if (retournes.isEmpty()) {
            return false;
        }

        plateau.poser(pos, joueurCourant);
        for (Position r : retournes) {
            plateau.poser(r, joueurCourant);
        }

        // Écoconception : on réutilise le résultat de la passe au lieu d'appeler estTerminee()
        Couleur adverse = joueurCourant.adverse();
        if (aUnCoup(adverse)) {
            joueurCourant = adverse;              // l'adversaire peut jouer : la partie continue
        } else if (!aUnCoup(joueurCourant)) {     // l'adversaire passe, et le joueur courant ne peut pas jouer non plus : fin
            notifications.partieTerminee(plateau.compter(Couleur.NOIR), plateau.compter(Couleur.BLANC));
        }

        return true;
    }

    public boolean estTerminee() {
        return !aUnCoup(Couleur.NOIR) && !aUnCoup(Couleur.BLANC);
    }
}

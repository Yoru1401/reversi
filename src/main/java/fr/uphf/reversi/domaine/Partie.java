package fr.uphf.reversi.domaine;

import java.util.List;

public class Partie {
    private final Plateau plateau;
    private final Regles regles = new Regles();
    private Couleur joueurCourant = Couleur.NOIR;

    public Partie() {
        this(Plateau.initial());
    }

    public Partie(Plateau plateau) {
        this.plateau = plateau;
    } // sert aux tests : on fixe une position précise

    public Plateau plateau() {
        return plateau;
    }

    public Couleur joueurCourant() {
        return joueurCourant;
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
        joueurCourant = joueurCourant.adverse();
        return true;
    }
}

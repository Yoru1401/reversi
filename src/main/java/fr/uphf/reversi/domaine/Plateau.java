package fr.uphf.reversi.domaine;

public class Plateau {
    public static final int TAILLE = 8;
    private final Couleur[][] cases = new Couleur[TAILLE][TAILLE]; // null = case vide

    public static Plateau initial() {
        Plateau p = new Plateau();
        p.poser(new Position(3, 3), Couleur.BLANC);
        p.poser(new Position(3, 4), Couleur.NOIR);
        p.poser(new Position(4, 3), Couleur.NOIR);
        p.poser(new Position(4, 4), Couleur.BLANC);
        return p;
    }
    public Couleur get(Position pos)            { return cases[pos.ligne()][pos.colonne()]; }
    public void poser(Position pos, Couleur c)  { cases[pos.ligne()][pos.colonne()] = c; }
    public boolean contient(Position pos) {
        return pos.ligne() >= 0 && pos.ligne() < TAILLE
            && pos.colonne() >= 0 && pos.colonne() < TAILLE;
    }
}

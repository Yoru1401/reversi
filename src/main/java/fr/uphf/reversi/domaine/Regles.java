package fr.uphf.reversi.domaine;

import java.util.ArrayList;
import java.util.List;

public class Regles {
    public List<Position> pionsRetournes(Plateau p, Position caseJouee, Couleur joueur) {
        return retournesDansDirection(p, caseJouee, joueur, 1, 0);
    }

    private List<Position> retournesDansDirection(Plateau p, Position caseJouee, Couleur joueur, int dl, int dc) {
        List<Position> candidats = new ArrayList<>();
        Position pos = new Position(caseJouee.ligne() + dl, caseJouee.colonne() + dc);
        while (p.contient(pos) && p.get(pos) == joueur.adverse()) {
            candidats.add(pos);
            pos = new Position(pos.ligne() + dl, pos.colonne() + dc);
        }
        if (p.contient(pos) && p.get(pos) == joueur) {
            return candidats;
        }
        return new ArrayList<>();
    }
}

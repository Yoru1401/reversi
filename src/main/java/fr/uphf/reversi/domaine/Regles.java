package fr.uphf.reversi.domaine;

import java.util.ArrayList;
import java.util.List;

public class Regles {
    private static final int[][] DIRECTIONS = {
            { -1, -1 }, { -1, 0 }, { -1, 1 },
            { 0, -1 }, { 0, 1 },
            { 1, -1 }, { 1, 0 }, { 1, 1 }
    };

    public List<Position> pionsRetournes(Plateau p, Position caseJouee, Couleur joueur) {
        if (!p.contient(caseJouee) || p.get(caseJouee) != null) {
            return new ArrayList<>(); // hors plateau ou case occupée : coup illégal
        }
        List<Position> resultat = new ArrayList<>();
        for (int[] d : DIRECTIONS) {
            resultat.addAll(retournesDansDirection(p, caseJouee, joueur, d[0], d[1]));
        }
        return resultat;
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

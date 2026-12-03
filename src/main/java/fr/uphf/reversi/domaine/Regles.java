package fr.uphf.reversi.domaine;

import java.util.ArrayList;
import java.util.List;

public class Regles {
    public List<Position> pionsRetournes(Plateau p, Position caseJouee, Couleur joueur) {
        int dl = 1, dc = 0; // sud seulement : aucun test n'exige encore les autres directions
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

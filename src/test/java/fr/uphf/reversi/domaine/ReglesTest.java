package fr.uphf.reversi.domaine;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class ReglesTest {
    private final Regles regles = new Regles();

    @Test
    void coupLoinDesPionsNeRetourneRien() {
        List<Position> r = regles.pionsRetournes(Plateau.initial(), new Position(0, 0), Couleur.NOIR);
        assertTrue(r.isEmpty());
    }

    @Test
    void premierCoupNoirRetourneUnPion() {
        List<Position> r = regles.pionsRetournes(Plateau.initial(), new Position(2, 3), Couleur.NOIR);
        assertEquals(List.of(new Position(3, 3)), r);
    }

    @Test
    void suiteNonFermeeNeRetourneRien() {
        Plateau p = new Plateau();
        p.poser(new Position(1, 0), Couleur.BLANC);
        List<Position> r = regles.pionsRetournes(p, new Position(0, 0), Couleur.NOIR);
        assertTrue(r.isEmpty());
    }

    @Test
    void coupVersLEstRetourne() {
        List<Position> r = regles.pionsRetournes(Plateau.initial(), new Position(3, 2), Couleur.NOIR);
        assertEquals(List.of(new Position(3, 3)), r);
    }

    @Test
    void coupSurCaseOccupeeNeRetourneRien() {
        Plateau p = new Plateau();
        p.poser(new Position(0, 1), Couleur.BLANC);
        p.poser(new Position(0, 2), Couleur.BLANC);
        p.poser(new Position(0, 3), Couleur.NOIR);
        List<Position> r = regles.pionsRetournes(p, new Position(0, 1), Couleur.NOIR);
        assertTrue(r.isEmpty());
    }

    @Test
    void coupHorsPlateauNeRetourneRien() {
        List<Position> r = regles.pionsRetournes(Plateau.initial(), new Position(8, 0), Couleur.NOIR);
        assertTrue(r.isEmpty());
    }

}

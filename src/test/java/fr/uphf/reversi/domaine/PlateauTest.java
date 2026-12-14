package fr.uphf.reversi.domaine;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PlateauTest {
    @Test
    void compterLesPionsDUneCouleur() {
        Plateau p = Plateau.initial();
        p.poser(new Position(0, 0), Couleur.NOIR);
        assertEquals(3, p.compter(Couleur.NOIR));
        assertEquals(2, p.compter(Couleur.BLANC));
    }
}

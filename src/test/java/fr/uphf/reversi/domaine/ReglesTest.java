package fr.uphf.reversi.domaine;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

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
}

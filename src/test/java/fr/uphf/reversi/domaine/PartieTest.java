package fr.uphf.reversi.domaine;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PartieTest {

    @Test
    void premierCoupEstAppliqueEtDonneLeTraitABlanc() {
        Partie partie = new Partie();
        assertTrue(partie.jouer(new Position(2, 3)));
        assertEquals(Couleur.NOIR, partie.plateau().get(new Position(2, 3)));  // pion posé
        assertEquals(Couleur.NOIR, partie.plateau().get(new Position(3, 3)));  // pion retourné
        assertEquals(Couleur.BLANC, partie.joueurCourant());
    }
}
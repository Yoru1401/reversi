package fr.uphf.reversi.domaine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class PartieTest {

    @Test
    void premierCoupEstAppliqueEtDonneLeTraitABlanc() {
        Partie partie = new Partie(new NotificationEspion());
        assertTrue(partie.jouer(new Position(2, 3)));
        assertEquals(Couleur.NOIR, partie.plateau().get(new Position(2, 3))); // pion posé
        assertEquals(Couleur.NOIR, partie.plateau().get(new Position(3, 3))); // pion retourné
        assertEquals(Couleur.BLANC, partie.joueurCourant());
    }

    @Test
    void coupIllegalEstRefuse() {
        Partie partie = new Partie(new NotificationEspion());
        assertFalse(partie.jouer(new Position(0, 0)));
        assertNull(partie.plateau().get(new Position(0, 0)));
        assertEquals(Couleur.NOIR, partie.joueurCourant());
    }

    @Test
    void joueurSansCoupPasseSonTour() {
        Plateau p = new Plateau();
        p.poser(new Position(0, 0), Couleur.NOIR);
        p.poser(new Position(0, 1), Couleur.BLANC);
        p.poser(new Position(7, 0), Couleur.NOIR);
        p.poser(new Position(7, 1), Couleur.BLANC);
        Partie partie = new Partie(p, new NotificationEspion());

        partie.jouer(new Position(0, 2));

        assertEquals(Couleur.NOIR, partie.joueurCourant()); // Blanc passe, Noir rejoue
    }

    @Test
    void partieInitialeNEstPasTerminee() {
        assertFalse(new Partie(new NotificationEspion()).estTerminee());
    }

    @Test
    void partieTermineeQuandPersonneNePeutJouer() {
        Plateau p = new Plateau();
        p.poser(new Position(0, 0), Couleur.NOIR);
        p.poser(new Position(0, 1), Couleur.BLANC);
        p.poser(new Position(7, 0), Couleur.NOIR);
        p.poser(new Position(7, 1), Couleur.BLANC);
        Partie partie = new Partie(p, new NotificationEspion());

        partie.jouer(new Position(0, 2)); // Blanc passe
        partie.jouer(new Position(7, 2)); // plus aucun pion blanc

        assertTrue(partie.estTerminee());
    }

    @Test
    void finDePartieNotifieLeScoreUneSeuleFois() {
        Plateau p = new Plateau();
        p.poser(new Position(0, 0), Couleur.NOIR);
        p.poser(new Position(0, 1), Couleur.BLANC);
        p.poser(new Position(7, 0), Couleur.NOIR);
        p.poser(new Position(7, 1), Couleur.BLANC);
        NotificationEspion espion = new NotificationEspion();
        Partie partie = new Partie(p, espion);

        partie.jouer(new Position(0, 2)); // Blanc passe : la partie continue
        partie.jouer(new Position(7, 2)); // fin

        assertEquals(1, espion.appels);
        assertEquals(6, espion.noirs);
        assertEquals(0, espion.blancs);
    }

}
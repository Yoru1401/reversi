package fr.uphf.reversi.domaine;

import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class MesureEcoconceptionTest {

    @Test
    void lecturesDuPlateauSurUnePartieFixe() {
        PlateauCompteur plateau = new PlateauCompteur();
        Partie partie = new Partie(plateau, new NotificationEspion());
        Regles regles = new Regles();
        int coups = 0;

        while (true) {
            plateau.actif = false;                     // le choix du coup n'est pas mesuré
            if (partie.estTerminee()) break;
            Position coup = premierCoupLegal(regles, plateau, partie.joueurCourant());

            plateau.actif = true;                      // seul jouer() est mesuré
            assertTrue(partie.jouer(coup));
            coups++;
        }
        plateau.actif = false;

        System.out.println("MESURE coups=" + coups + " lectures=" + plateau.lectures);
        assertTrue(partie.estTerminee());
    }

    private Position premierCoupLegal(Regles regles, Plateau p, Couleur joueur) {
        for (int l = 0; l < Plateau.TAILLE; l++) {
            for (int c = 0; c < Plateau.TAILLE; c++) {
                Position pos = new Position(l, c);
                if (!regles.pionsRetournes(p, pos, joueur).isEmpty()) {
                    return pos;
                }
            }
        }
        return null;
    }
}

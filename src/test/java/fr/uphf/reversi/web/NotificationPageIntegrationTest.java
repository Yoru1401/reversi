package fr.uphf.reversi.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import org.junit.jupiter.api.Test;

import fr.uphf.reversi.domaine.Couleur;
import fr.uphf.reversi.domaine.Partie;
import fr.uphf.reversi.domaine.Plateau;
import fr.uphf.reversi.domaine.Position;

class NotificationPageIntegrationTest {

    @Test
    void finDePartieAfficheLeVainqueurDansLaPage() {
        Plateau p = new Plateau();
        p.poser(new Position(0, 0), Couleur.NOIR);
        p.poser(new Position(0, 1), Couleur.BLANC);
        p.poser(new Position(7, 0), Couleur.NOIR);
        p.poser(new Position(7, 1), Couleur.BLANC);
        NotificationPage page = new NotificationPage();       // le VRAI adapter
        Partie partie = new Partie(p, page);

        partie.jouer(new Position(0, 2));                     // Blanc passe
        assertNull(page.message());                           // pas encore de message
        partie.jouer(new Position(7, 2));                     // fin : 6 à 0

        assertEquals("Noir gagne 6 à 0", page.message());
    }
}

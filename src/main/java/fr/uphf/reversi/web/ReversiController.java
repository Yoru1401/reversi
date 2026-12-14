package fr.uphf.reversi.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import fr.uphf.reversi.domaine.Couleur;
import fr.uphf.reversi.domaine.Partie;
import fr.uphf.reversi.domaine.Plateau;
import fr.uphf.reversi.domaine.Position;

@Controller
public class ReversiController {
    private final NotificationPage notifications;
    private Partie partie;

    public ReversiController(NotificationPage notifications) { // Spring passe l'objet qu'il a créé
        this.notifications = notifications;
        this.partie = new Partie(notifications);
    }

    @GetMapping("/")
    public String afficher(Model model) {
        model.addAttribute("cases", grille());
        model.addAttribute("joueur", partie.joueurCourant());
        model.addAttribute("noirs", partie.plateau().compter(Couleur.NOIR));
        model.addAttribute("blancs", partie.plateau().compter(Couleur.BLANC));
        model.addAttribute("message", notifications.message());
        return "plateau";
    }

    // Écoconception : 1 requête par clic au lieu de 2 (plus de redirection)
    @GetMapping("/jouer")
    public String jouer(@RequestParam("l") int l, @RequestParam("c") int c, Model model) {
        partie.jouer(new Position(l, c)); // le domaine décide si le coup est légal
        return afficher(model);
    }

    @GetMapping("/nouvelle")
    public String nouvelle() {
        notifications.effacer();
        partie = new Partie(notifications);
        return "redirect:/";
    }

    // Traduit le plateau en textes simples pour Thymeleaf : "NOIR", "BLANC" ou "VIDE"
    private String[][] grille() {
        String[][] g = new String[Plateau.TAILLE][Plateau.TAILLE];
        for (int l = 0; l < Plateau.TAILLE; l++) {
            for (int c = 0; c < Plateau.TAILLE; c++) {
                Couleur couleur = partie.plateau().get(new Position(l, c));
                g[l][c] = (couleur == null) ? "VIDE" : couleur.name();
            }
        }
        return g;
    }
}

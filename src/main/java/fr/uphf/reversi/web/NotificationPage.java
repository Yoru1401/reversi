package fr.uphf.reversi.web;

import org.springframework.stereotype.Component;

import fr.uphf.reversi.domaine.NotificationPort;

@Component
public class NotificationPage implements NotificationPort {
    private String message;
    
    @Override
    public void partieTerminee(int pionsNoirs, int pionsBlancs) {
        if (pionsNoirs > pionsBlancs) {
            message = "Noir gagne " + pionsNoirs + " à " + pionsBlancs;
        } else if (pionsBlancs > pionsNoirs) {
            message = "Blanc gagne " + pionsBlancs + " à " + pionsNoirs;
        } else {
            message = "Égalité, " + pionsNoirs + " partout";
        }
    }

    public String message() { return message; }
    public void effacer()   { message = null; }
}

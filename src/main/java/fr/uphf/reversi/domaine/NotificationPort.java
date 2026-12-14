package fr.uphf.reversi.domaine;

public interface NotificationPort {
    void partieTerminee(int pionsNoirs, int pionsBlancs);
}

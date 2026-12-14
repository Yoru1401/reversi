package fr.uphf.reversi.domaine;

class NotificationEspion implements NotificationPort {
    int appels = 0;
    int noirs;
    int blancs;

    @Override
    public void partieTerminee(int pionsNoirs, int pionsBlancs) {
        appels++;
        noirs = pionsNoirs;
        blancs = pionsBlancs;
    }
}

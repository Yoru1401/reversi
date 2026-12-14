package fr.uphf.reversi.domaine;

// Plateau de mesure : compte les appels à get() quand le compteur est actif
class PlateauCompteur extends Plateau {
    long lectures = 0;
    boolean actif = false;

    PlateauCompteur() {
        // même position de départ que Plateau.initial()
        poser(new Position(3, 3), Couleur.BLANC);
        poser(new Position(3, 4), Couleur.NOIR);
        poser(new Position(4, 3), Couleur.NOIR);
        poser(new Position(4, 4), Couleur.BLANC);
    }

    @Override
    public Couleur get(Position pos) {
        if (actif) lectures++;
        return super.get(pos);
    }
}

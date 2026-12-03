package fr.uphf.reversi.domaine;

public enum Couleur {
    NOIR, BLANC;
    public Couleur adverse() { return this == NOIR ? BLANC : NOIR; }
}
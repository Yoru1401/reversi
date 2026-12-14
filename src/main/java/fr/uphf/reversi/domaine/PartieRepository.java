package fr.uphf.reversi.domaine;

// Port sortant : le domaine dit "une partie doit être rangée quelque part", sans dire où
public interface PartieRepository {
    Partie charger();
    void sauvegarder(Partie partie);
}

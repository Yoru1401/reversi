package fr.uphf.reversi.stockage;

import org.springframework.stereotype.Component;

import fr.uphf.reversi.domaine.Partie;
import fr.uphf.reversi.domaine.PartieRepository;

// Adapter : la partie est gardée en mémoire (le sujet interdit la base de données)
@Component
public class PartieEnMemoire implements PartieRepository {
    private Partie partie;

    @Override
    public Partie charger() {
        return partie;
    }

    @Override
    public void sauvegarder(Partie partie) {
        this.partie = partie;
    }
}

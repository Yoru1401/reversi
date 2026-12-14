package fr.uphf.reversi.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import fr.uphf.reversi.domaine.Couleur;

@SpringBootTest
@AutoConfigureMockMvc
class ReversiControllerIntegrationTest {

    @Autowired
    MockMvc mvc;

    @Test
    void unCoupJoueParHttpEstAppliqueEtAffiche() throws Exception {
        // Une seule partie partagée (un seul contrôleur) : on repart d'une partie neuve
        mvc.perform(get("/nouvelle"))
           .andExpect(status().is3xxRedirection());

        // Noir joue (2,3), comme un clic sur la case
        mvc.perform(get("/jouer").param("l", "2").param("c", "3"))
           .andExpect(status().is3xxRedirection())
           .andExpect(redirectedUrl("/"));

        // La page affiche le nouvel état
        mvc.perform(get("/"))
           .andExpect(status().isOk())
           .andExpect(view().name("plateau"))
           .andExpect(model().attribute("noirs", 4))
           .andExpect(model().attribute("blancs", 1))
           .andExpect(model().attribute("joueur", Couleur.BLANC));
    }
}

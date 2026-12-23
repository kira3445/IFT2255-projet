package ca.udem.ift2255.planif.service;

import ca.udem.ift2255.planif.client.Catalogue;
import ca.udem.ift2255.planif.client.Repertoire;
import ca.udem.ift2255.planif.modele.Cours;
import ca.udem.ift2255.planif.modele.CoursOffert;
import ca.udem.ift2255.planif.modele.Section;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static ca.udem.ift2255.planif.JeuDeDonnees.ift2015;
import static ca.udem.ift2255.planif.JeuDeDonnees.ift2035;
import static ca.udem.ift2255.planif.JeuDeDonnees.ift2255;
import static ca.udem.ift2255.planif.JeuDeDonnees.section;
import static ca.udem.ift2255.planif.JeuDeDonnees.sessionAutomne;
import static ca.udem.ift2255.planif.JeuDeDonnees.sessionFuture;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * T19 (E9, CA-9.1) et T22 (E11, CA-11.1) : l'offre consolidée d'une session,
 * sans service externe (bouchon Planifium).
 */
class OffreServiceTest {

    /** Bouchon du répertoire : catalogue et horaires programmables, sans réseau. */
    private static class BouchonRepertoire implements Repertoire {
        private final List<Cours> catalogue;
        private final Map<String, List<Section>> horaires;

        BouchonRepertoire(List<Cours> catalogue, Map<String, List<Section>> horaires) {
            this.catalogue = catalogue;
            this.horaires = horaires;
        }

        @Override
        public Catalogue obtenirCatalogue() {
            return new Catalogue(catalogue, null, false, false);
        }

        @Override
        public Optional<Cours> obtenirCours(String sigle) {
            return catalogue.stream().filter(c -> c.code().equals(sigle)).findFirst();
        }

        @Override
        public List<Section> obtenirHoraire(String sigle, String session) {
            return horaires.getOrDefault(sigle, List.of());
        }

        @Override
        public List<Cours> rechercherParNom(String terme) {
            String cible = terme == null ? "" : terme.toLowerCase();
            return catalogue.stream()
                    .filter(c -> c.titre().toLowerCase().contains(cible))
                    .toList();
        }
    }

    @Test
    @DisplayName("T19 — une session sans offre publiée renvoie une liste vide, sans erreur")
    void t19_aucuneOffre_listeVideSansErreur() {
        OffreService service = new OffreService(new BouchonRepertoire(List.of(), Map.of()));

        List<CoursOffert> offre = assertDoesNotThrow(() -> service.consulterOffre(sessionAutomne()));

        assertTrue(offre.isEmpty());
    }

    @Test
    @DisplayName("T22 — un cours absent de la session future est signalé « non offert »")
    void t22_coursAbsentSessionFuture_marqueNonOffert() {
        var horaires = Map.of(
                "IFT2255", List.of(section("IFT2255-A", ift2255(), "H27", DayOfWeek.MONDAY, 9, 12, 40, 10)),
                "IFT2015", List.of(section("IFT2015-A", ift2015(), "H27", DayOfWeek.MONDAY, 11, 14, 40, 10))
                // IFT2035 : aucune section pour H27
        );
        OffreService service = new OffreService(
                new BouchonRepertoire(List.of(ift2255(), ift2015(), ift2035()), horaires));

        List<CoursOffert> offre = service.consulterOffre(sessionFuture());

        CoursOffert ift2035 = offre.stream()
                .filter(o -> o.cours().code().equals("IFT2035"))
                .findFirst()
                .orElseThrow();
        assertFalse(ift2035.estOffert(), "IFT2035 doit être marqué « non offert »");
    }
}

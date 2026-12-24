package ca.udem.ift2255.planif.service;

import ca.udem.ift2255.planif.JeuDeDonnees;
import ca.udem.ift2255.planif.client.CalendrierClient;
import ca.udem.ift2255.planif.depot.DepotDonnees;
import ca.udem.ift2255.planif.modele.*;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.DayOfWeek;
import java.util.List;
import java.util.Map;

import static ca.udem.ift2255.planif.DonneesRegles.*;
import static org.junit.jupiter.api.Assertions.*;

/** T24 et les chemins normal et d'échec d'ajouter, valider et retirer. */
class PlanServiceTest {

    private static final Cours IFT2255 = cours("IFT2255");
    private static final Cours IFT2015 = cours("IFT2015");

    private final DepotDonnees depot = new DepotDonnees();

    private final Map<String, List<Section>> horaires = Map.of(
            "IFT2255", List.of(seance("A-C", IFT2255, DayOfWeek.MONDAY, 9, 12),
                    seance("A-TP", IFT2255, DayOfWeek.FRIDAY, 13, 15)),
            "IFT2015", List.of(seance("A-C", IFT2015, DayOfWeek.MONDAY, 11, 14),
                    seance("B-C", IFT2015, DayOfWeek.TUESDAY, 9, 12)),
            "IFT2035", List.of(seance("A-C", cours("IFT2035"), DayOfWeek.MONDAY, 12, 15)),
            "IFT1227", List.of(seance("A-C", cours("IFT1227"), DayOfWeek.WEDNESDAY, 9, 12)));

    private PlanService service(Clock horloge) {
        ProfilService profils = new ProfilService(null) {
            @Override
            public Etudiant getProfil(String matricule) {
                return JeuDeDonnees.ana();
            }
        };
        return new PlanService(new OffreService(repertoire(horaires)), new ContrainteService(horloge),
                depot, profils, new CalendrierClient("test"));
    }

    private final PlanService service = service(horloge(9, 1, 12, 0));

    @Test
    void t24_suggestionsDepuisPlanVide() {
        List<Section> suggestions = service.suggererPlan("1111111", "A26");

        assertEquals(List.of("A-C", "A-TP", "B-C", "A-C", "A-C"),
                suggestions.stream().map(Section::getId).toList());
        assertTrue(depot.trouverPlan("1111111", "A26").getSections().isEmpty());
    }

    @Test
    void ajout_ajouteToutesLesSeancesDuGroupe() {
        ResultatVerification r = service.ajouterCours("1111111", "A26", "IFT2255", "A-C");

        assertFalse(r.estBloquant());
        assertEquals(2, depot.trouverPlan("1111111", "A26").getSections().size());
        assertEquals(3, depot.trouverPlan("1111111", "A26").getCredits());
    }

    @Test
    void ajout_conflitRefuseEtPlanInchange() {
        service.ajouterCours("1111111", "A26", "IFT2255", "A-C");

        ResultatVerification r = service.ajouterCours("1111111", "A26", "IFT2015", "A-C");

        assertTrue(r.estBloquant());
        assertEquals(3, depot.trouverPlan("1111111", "A26").getCredits());
    }

    @Test
    void ajout_horaireIndisponible_refuse() {
        ResultatVerification r = service.ajouterCours("1111111", "A26", "IFT9999", "A-C");

        assertTrue(r.estBloquant());
    }

    @Test
    void validation_signaleLeTempsPlein() {
        service.ajouterCours("1111111", "A26", "IFT2255", "A-C");

        List<ResultatRegle> lignes = service.validerPlan("1111111", "A26");

        assertTrue(lignes.stream().noneMatch(l -> l.resultat().estBloquant()));
        assertEquals(EtatVerification.AVERTISSEMENT, lignes.get(5).resultat().etat());
    }

    @Test
    void validation_apresLaDateDeModification_bloque() {
        List<ResultatRegle> lignes = service(horloge(10, 1, 12, 0)).validerPlan("1111111", "A26");

        assertTrue(lignes.get(0).resultat().estBloquant());
    }

    @Test
    void retrait_avantLaDateLimite_retireToutLeCours() {
        service.ajouterCours("1111111", "A26", "IFT2255", "A-C");

        ResultatVerification r = service.retirerCours("1111111", "A26", "IFT2255");

        assertFalse(r.estBloquant());
        assertTrue(depot.trouverPlan("1111111", "A26").getSections().isEmpty());
    }

    @Test
    void retrait_apresLaDateDAbandon_refuseEtGardeLePlan() {
        service.ajouterCours("1111111", "A26", "IFT2255", "A-C");

        ResultatVerification r = service(horloge(11, 7, 0, 0)).retirerCours("1111111", "A26", "IFT2255");

        assertTrue(r.estBloquant());
        assertEquals(3, depot.trouverPlan("1111111", "A26").getCredits());
    }
}

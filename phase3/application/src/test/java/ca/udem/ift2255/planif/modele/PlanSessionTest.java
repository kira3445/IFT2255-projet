package ca.udem.ift2255.planif.modele;

import ca.udem.ift2255.planif.JeuDeDonnees;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.util.List;

import static ca.udem.ift2255.planif.DonneesRegles.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

/** T09 : retirer annule exactement un ajout. */
class PlanSessionTest {

    @Test
    void t09_ajoutPuisRetrait() {
        PlanSession plan = plan12(JeuDeDonnees.ana());
        List<Section> avant = List.copyOf(plan.getSections());
        Section seance = seance("A-C", cours("IFT2015"), DayOfWeek.MONDAY, 9, 12);

        plan.ajouter(seance);
        plan.retirer(seance);

        assertEquals(avant, plan.getSections());
        assertEquals(12, plan.getCredits());
    }
}

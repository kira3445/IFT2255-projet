package ca.udem.ift2255.planif.service;

import ca.udem.ift2255.planif.DonneesRegles;
import ca.udem.ift2255.planif.JeuDeDonnees;
import ca.udem.ift2255.planif.modele.*;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.util.List;

import static ca.udem.ift2255.planif.DonneesRegles.*;
import static org.junit.jupiter.api.Assertions.*;

/** T01 à T08, T10 à T13 et T18 (B3). */
class ContrainteServiceTest {

    private final ContrainteService regles = service();

    @Test
    void t01_prealableSatisfait() {
        ResultatVerification r = regles.verifierPrealables(JeuDeDonnees.ana(), JeuDeDonnees.ift2255());

        assertEquals(EtatVerification.VALIDE, r.etat());
    }

    @Test
    void t02_prealableManquant() {
        ResultatVerification r = regles.verifierPrealables(JeuDeDonnees.ben(), JeuDeDonnees.ift2255());

        assertTrue(r.estBloquant());
        assertTrue(r.constats().get(0).motif().contains("IFT1025"));
    }

    @Test
    void t03_prealablesInconnus_nonVerifie() {
        ResultatVerification r = regles.verifierPrealables(JeuDeDonnees.ana(), JeuDeDonnees.stt2000());

        assertEquals(EtatVerification.NON_VERIFIE, r.etat());
    }

    @Test
    void t04_chevauchement() {
        PlanSession plan = planVide(JeuDeDonnees.ana());
        plan.ajouter(seance("A-C", cours("IFT2255"), DayOfWeek.MONDAY, 9, 12));

        ResultatVerification r = regles.verifierHoraire(plan, seance("A-C", cours("IFT2015"), DayOfWeek.MONDAY, 11, 14));

        assertTrue(r.estBloquant());
    }

    @Test
    void t05_sectionsQuiSeTouchent() {
        PlanSession plan = planVide(JeuDeDonnees.ana());
        plan.ajouter(seance("A-C", cours("IFT2255"), DayOfWeek.MONDAY, 9, 12));

        ResultatVerification r = regles.verifierHoraire(plan, seance("A-C", cours("IFT2035"), DayOfWeek.MONDAY, 12, 15));

        assertEquals(EtatVerification.VALIDE, r.etat());
    }

    @Test
    void t06_plafondAtteintExactement() {
        PlanSession plan = plan12(JeuDeDonnees.ana());

        ResultatVerification r = regles.verifierPlafond(plan, cours("IFT2015"));

        assertEquals(EtatVerification.VALIDE, r.etat());
    }

    @Test
    void t07_plafondDepasse() {
        PlanSession plan = plan12(JeuDeDonnees.ana());
        plan.ajouter(seance("A-C", cours("IFT2035"), DayOfWeek.MONDAY, 12, 15));

        ResultatVerification r = regles.verifierPlafond(plan, cours("IFT2015"));

        assertTrue(r.estBloquant());
        assertEquals("Plafond dépassé : 18 crédits, maximum 15.", r.constats().get(0).motif());
    }

    @Test
    void t08_blocPlein() {
        Etudiant ana = new Etudiant(1, "Ana", "", "1111111", 30, List.of("ECN1000"));

        ResultatVerification r = regles.verifierBlocs(planVide(ana), cours("COM2001"));

        assertTrue(r.estBloquant());
        assertTrue(r.constats().get(0).motif().contains("Bloc optionnel"));
    }

    @Test
    void t10_perteDuTempsPlein() {
        PlanSession plan = plan12(JeuDeDonnees.ana());

        ResultatVerification r = regles.verifierTempsPlein(plan, plan.getSections().get(0),
                JeuDeDonnees.sessionAutomne());

        assertEquals(EtatVerification.AVERTISSEMENT, r.etat());
        assertTrue(r.constats().get(0).motif().contains("il manque 3 crédits"));
    }

    @Test
    void t11_dernierMomentPermis() {
        ContrainteService limite = new ContrainteService(horloge(9, 16, 23, 59));

        ResultatVerification r = limite.verifierDateLimite(JeuDeDonnees.sessionAutomne(), TypeOperation.MODIFICATION);

        assertEquals(EtatVerification.VALIDE, r.etat());
    }

    @Test
    void t12_uneMinuteTropTard() {
        ContrainteService apres = new ContrainteService(horloge(9, 17, 0, 0));

        ResultatVerification r = apres.verifierDateLimite(JeuDeDonnees.sessionAutomne(), TypeOperation.MODIFICATION);

        assertTrue(r.estBloquant());
    }

    @Test
    void t13_abandonApresLaDateLimite() {
        ContrainteService apres = new ContrainteService(horloge(11, 7, 0, 0));

        ResultatVerification r = apres.verifierDateLimite(JeuDeDonnees.sessionAutomne(), TypeOperation.ABANDON);

        assertTrue(r.estBloquant());
    }

    @Test
    void t18_chargeTropElevee() {
        Etudiant etudiant = new Etudiant(1, "Ana", "", "1111111", 10, List.of());
        List<Cours> cinq = List.of(cours("IFT1227"), cours("IFT1575"), cours("IFT1005"),
                cours("IFT2105"), cours("IFT2035"));

        ResultatVerification r = regles.verifierCharge(etudiant, cinq);

        assertEquals(EtatVerification.AVERTISSEMENT, r.etat());
        assertTrue(r.constats().get(0).motif().contains("45 h"));
    }
}

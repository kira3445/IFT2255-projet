package ca.udem.ift2255.planif;

import ca.udem.ift2255.planif.client.NotificationClient;
import ca.udem.ift2255.planif.modele.*;
import ca.udem.ift2255.planif.service.DemandeService;
import ca.udem.ift2255.planif.service.DemandeService.Candidature;
import ca.udem.ift2255.planif.service.ProfilService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import static ca.udem.ift2255.planif.modele.StatutDemande.*;
import static org.junit.jupiter.api.Assertions.*;

class SamyTest {
    @TempDir Path dossier;
    private final Clock horloge =
            Clock.fixed(Instant.parse("2026-12-22T17:00:00Z"), ZoneId.of("America/Toronto"));
    private final LocalDate jour = LocalDate.now(horloge);

    private static class Notifications extends NotificationClient {
        int appels;
        boolean panne;

        Notifications() {
            super("simulation");
        }

        @Override
        public void envoyerNotification(String message, List<String> destinataires) {
            appels++;
            if (panne) {
                throw new IllegalStateException("Panne");
            }
        }
    }

    private final Notifications client = new Notifications();

    private DemandeService service() {
        return new DemandeService(
                JeuDeDonnees.mapper().findAndRegisterModules(), dossier.toString(), horloge, client);
    }

    private Candidature candidature(int jours) {
        return new Candidature(1, TypeDemande.ENCADREMENT, "1111111", null, EN_ATTENTE,
                jour.plusDays(jours - 14), jour.plusDays(jours))
                .pourOffre(1, 3);
    }

    @Test
    void t15_refusLibereLesCredits() {
        PlanSession plan = new PlanSession(1, "1111111", "A26");
        for (int i = 0; i < 4; i++) {
            Cours cours = new Cours("IFT100" + i, "Cours " + i, 3, List.of(), "");
            plan.ajouter(JeuDeDonnees.section("A" + i, cours, "A26", DayOfWeek.of(i + 1), 9, 12, 40, 10));
        }
        Section provisoire =
                JeuDeDonnees.section("B", JeuDeDonnees.ift2035(), "A26", DayOfWeek.FRIDAY, 9, 12, 40, 10);
        plan.ajouter(provisoire);
        Demande demande =
                new Demande(1, TypeDemande.INSCRIPTION, "1111111", provisoire.getId(), EN_ATTENTE, jour, null);
        DemandeService service = service();

        service.traiterReponse(demande, plan, false);

        assertEquals(REFUSEE, demande.getStatut());
        assertEquals(12, plan.getCredits());
        assertFalse(plan.contient(provisoire.getId()));
    }

    @Test
    void t16_avertissementDeuxJoursAvant() {
        Candidature demande = candidature(2);
        DemandeService service = service();

        service.verifierExpirations(demande);

        assertEquals(1, client.appels);
        assertTrue(demande.isAverti());
        assertEquals(EN_ATTENTE, demande.getStatut());
    }

    @Test
    void t17_expirationMalgrePanne() {
        client.panne = true;
        Candidature demande = candidature(-1);
        DemandeService service = service();

        service.verifierExpirations(demande);

        assertEquals(3, client.appels);
        assertEquals(EXPIREE, demande.getStatut());
        assertEquals(0, demande.getCredits());
    }

    @Test
    void t21_avisSansCours() {
        Etudiant ben = JeuDeDonnees.ben();

        boolean permis = ProfilService.peutPublier(ben, "IFT2255");

        assertFalse(permis);
    }

    @Test
    void t25_offreComplete() {
        DemandeService service = service();

        IllegalArgumentException erreur =
                assertThrows(IllegalArgumentException.class, () -> service.soumettreDemande("1111111", 2));

        assertTrue(erreur.getMessage().contains("complète"));
        assertTrue(service.getDemandes("1111111").isEmpty());
    }
}
